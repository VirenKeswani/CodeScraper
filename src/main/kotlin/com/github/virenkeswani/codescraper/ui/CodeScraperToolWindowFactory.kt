package com.github.virenkeswani.codescraper.ui

import com.intellij.openapi.project.Project
import com.intellij.openapi.wm.ToolWindow
import com.intellij.openapi.wm.ToolWindowFactory
import com.intellij.ui.content.ContentFactory


class CodeScraperToolWindowFactory : ToolWindowFactory {
    override fun createToolWindowContent(project : Project, toolWindow: ToolWindow) {

        val panel = CodeScraperPanel(project)

        val content = ContentFactory.getInstance()
            .createContent(panel, "", false)

        toolWindow.contentManager.addContent(content)

    }

}