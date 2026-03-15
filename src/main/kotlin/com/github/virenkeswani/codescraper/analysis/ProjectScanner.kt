package com.github.virenkeswani.codescraper.analysis

import com.github.virenkeswani.codescraper.model.CallNode
import com.github.virenkeswani.codescraper.model.ClassNode
import com.github.virenkeswani.codescraper.model.MethodNode
import com.intellij.ide.highlighter.JavaFileType
import com.intellij.openapi.project.Project
import com.intellij.psi.*
import com.intellij.psi.search.FileTypeIndex
import com.intellij.psi.search.GlobalSearchScope

class ProjectScanner {

//    fun scanProject(project: Project): List<ClassNode> {
//
//        val classes = mutableListOf<ClassNode>()
//
//        val files = FileTypeIndex.getFiles(
//            JavaFileType.INSTANCE,
//            GlobalSearchScope.projectScope(project)
//        )
//
//        for (file in files) {
//
//            val psiFile = PsiManager.getInstance(project).findFile(file)
//
//            println("PSI FILE : $psiFile")
//
//            if (psiFile is PsiJavaFile) {
//
//                psiFile.classes.forEach { psiClass ->
//
//                    val classType = classifyClass(psiClass)
//
//                    // Ignore useless classes
//                    if (!isImportant(classType)) {
//                        return@forEach
//                    }
//
//                    println("Class : ${psiClass.name} [$classType]")
//
//                    val methods = mutableListOf<String>()
//
//                    psiClass.methods.forEach { method ->
//
//                        println("method : ${method.name}")
//
//                        methods.add(method.name)
//
//                        method.body?.accept(object : JavaRecursiveElementVisitor() {
//
//                            override fun visitMethodCallExpression(expression: PsiMethodCallExpression) {
//
//                                val resolvedMethod = expression.resolveMethod()
//                                val targetClass = resolvedMethod?.containingClass
//
//                                if (targetClass != null) {
//
//                                    val targetType = classifyClass(targetClass)
//
//                                    if (isImportant(targetType)) {
//
//                                        println(
//                                            "   calls -> ${targetClass.name}.${resolvedMethod.name} [$targetType]"
//                                        )
//                                    }
//                                }
//
//                                super.visitMethodCallExpression(expression)
//                            }
//                        })
//                    }
//
//                    classes.add(
//                        ClassNode(
//                            psiClass.name ?: "Unknown",
//                            methods
//                        )
//                    )
//                }
//            }
//        }
//
//        return classes
//    }
    fun scanProject(project: Project): List<ClassNode> {

        val classes = mutableListOf<ClassNode>()

        val files = FileTypeIndex.getFiles(
            JavaFileType.INSTANCE,
            GlobalSearchScope.projectScope(project)
        )
        print(files+"\n\n")
        for (file in files) {

            val psiFile = PsiManager.getInstance(project).findFile(file)

            if (psiFile is PsiJavaFile) {

                psiFile.classes.forEach { psiClass ->

                    val classType = classifyClass(psiClass)

                    if(classType == "Controller") {
                        print("$classType  :class \n\n")

                        if (!isImportant(classType)) {
                            return@forEach
                        }

                        val methodNodes = mutableListOf<MethodNode>()

                        psiClass.methods.forEach { method ->

                            val calls = mutableListOf<CallNode>()
                            print("$method  : methods\n")
                            print("$calls  :calls\n")
                            print("${method.body} : body \n\n\n")
                            method.body?.accept(object : JavaRecursiveElementVisitor() {

                                override fun visitMethodCallExpression(expression: PsiMethodCallExpression) {

                                    val resolvedMethod = expression.resolveMethod()
                                    val targetClass = resolvedMethod?.containingClass

                                    if (targetClass != null) {

                                        val targetType = classifyClass(targetClass)


                                        if (isImportant(targetType)) {

                                            val filePath =
                                                targetClass.containingFile?.virtualFile?.path
                                            calls.add(
                                                CallNode(
                                                    className = targetClass.name ?: "Unknown",
                                                    methodName = resolvedMethod.name,
                                                    type = targetType,
                                                    lineNumber = resolvedMethod.textOffset,
                                                    filePath = filePath
                                                )
                                            )
                                        }
                                    }

                                    super.visitMethodCallExpression(expression)
                                }
                            })

                            methodNodes.add(
                                MethodNode(
                                    name = method.name,
                                    requestType = method.annotations.joinToString { it.text },
                                    lineNumber = method.textOffset,
                                    filePath = psiClass.containingFile.virtualFile.path,
                                    calls = calls
                                )
                            )
                        }


                            classes.add(
                                ClassNode(
                                    name = psiClass.name ?: "Unknown",
                                    type = classType,
                                    filePath = psiClass.containingFile.virtualFile.path,
                                    methods = methodNodes
                                )
                            )
                    }
                }
            }
        }

        return classes
    }
    // Only classes we care about
    fun isImportant(type: String): Boolean {
        return type == "Controller" ||
                type == "Service" ||
                type == "Repository"
    }

    // Detect using annotations
    fun detectClassType(psiClass: PsiClass): String {

        psiClass.annotations.forEach {

            val annotation = it.qualifiedName

            when {
                annotation?.contains("RestController") == true -> return "Controller"
                annotation?.contains("Controller") == true -> return "Controller"
                annotation?.contains("Service") == true -> return "Service"
                annotation?.contains("Repository") == true -> return "Repository"
                annotation?.contains("Configuration") == true -> return "Config"
                annotation?.contains("Entity") == true -> return "Model"
            }
        }

        return "Unknown"
    }

    // Fallback using package name
    fun detectPackageType(psiClass: PsiClass): String {

        val pkg = psiClass.qualifiedName ?: ""

        return when {
            pkg.contains(".controller") -> "Controller"
            pkg.contains(".service") -> "Service"
            pkg.contains(".repository") -> "Repository"
            pkg.contains(".dto") -> "DTO"
            pkg.contains(".model") -> "Model"
            pkg.contains(".entity") -> "Model"
            pkg.contains(".config") -> "Config"
            else -> "Other"
        }
    }

    // Combine annotation + package detection
    fun classifyClass(psiClass: PsiClass): String {

        val annotationType = detectClassType(psiClass)

        if (annotationType != "Unknown") {
            return annotationType
        }

        return detectPackageType(psiClass)
    }
}