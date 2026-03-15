package com.github.virenkeswani.codescraper.ui

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.registerKotlinModule
import com.github.virenkeswani.codescraper.model.ClassNode
import com.github.virenkeswani.codescraper.model.MethodNode
import com.github.virenkeswani.codescraper.model.CallNode
import com.github.virenkeswani.codescraper.service.CodeScraperService
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.application.ReadAction
import com.intellij.openapi.components.service
import com.intellij.openapi.project.Project
import com.intellij.ui.components.JBScrollPane
import com.intellij.ui.treeStructure.Tree
import java.awt.BorderLayout
import javax.swing.JButton
import javax.swing.JPanel
import javax.swing.SwingUtilities
import javax.swing.tree.DefaultMutableTreeNode
import javax.swing.tree.DefaultTreeModel



class CodeScraperPanel(private val project: Project) : JPanel(BorderLayout()) {

    private val root = DefaultMutableTreeNode("Project")
    private val treeModel = DefaultTreeModel(root)
    private val tree = Tree(treeModel)

    init {

        val scanButton = JButton("Scan Project")

        scanButton.addActionListener {

            root.removeAllChildren()

            val dumbService = com.intellij.openapi.project.DumbService.getInstance(project)

            dumbService.runWhenSmart {

                ApplicationManager.getApplication().executeOnPooledThread {

                    val result = ReadAction.compute<List<ClassNode>, RuntimeException> {
                        project.service<CodeScraperService>().scan()
                    }


                    val mapper = jacksonObjectMapper().registerKotlinModule()

                    val json = mapper
                        .writerWithDefaultPrettyPrinter()
                        .writeValueAsString(result)

                    println(json)

                    SwingUtilities.invokeLater {

                        result.forEach { classNode ->

                            // Only show Controllers at root
                            if (classNode.type != "Controller") {
                                return@forEach
                            }

//                            val classTree =
//                                DefaultMutableTreeNode("${classNode.name} [${classNode.type}]")

                            val classTree = DefaultMutableTreeNode(classNode)
                            classNode.methods.forEach { method ->

//                                val methodTree =
//                                    DefaultMutableTreeNode("${method.name}()")
                                val methodTree = DefaultMutableTreeNode(method)

                                method.calls.forEach { call ->

//                                    val callTree =
//                                        DefaultMutableTreeNode(
//                                            "${call.className}.${call.methodName}()"
//                                        )
                                    val callTree = DefaultMutableTreeNode(call)

                                    methodTree.add(callTree)
                                }

                                classTree.add(methodTree)
                            }

                            root.add(classTree)
                        }

                        treeModel.reload()
                    }
                }
            }
        }

        add(scanButton, BorderLayout.NORTH)
        add(JBScrollPane(tree), BorderLayout.CENTER)



        tree.addMouseListener(object : java.awt.event.MouseAdapter() {

            override fun mouseClicked(e: java.awt.event.MouseEvent) {

                if (e.clickCount == 2) {

                    val path = tree.getPathForLocation(e.x, e.y) ?: return
                    val node = path.lastPathComponent as DefaultMutableTreeNode
                    val obj = node.userObject

                    when (obj) {

                        is MethodNode -> navigate(obj.filePath, obj.lineNumber)

                        is CallNode -> navigate(obj.filePath, obj.lineNumber)

                        is ClassNode -> navigate(obj.filePath, 0)
                    }
                }
            }
        })
    }

    private fun navigate(filePath: String?, offset: Int) {

        if (filePath == null) return

        val file = com.intellij.openapi.vfs.LocalFileSystem
            .getInstance()
            .findFileByPath(filePath) ?: return

        com.intellij.openapi.fileEditor.OpenFileDescriptor(
            project,
            file,
            offset
        ).navigate(true)
    }
}