package com.github.virenkeswani.codescraper.service

import com.github.virenkeswani.codescraper.analysis.ProjectScanner
import com.github.virenkeswani.codescraper.model.ClassNode
import com.intellij.openapi.components.Service
import com.intellij.openapi.project.Project

@Service(Service.Level.PROJECT)
class CodeScraperService(private val project: Project) {

    fun scan(): List<ClassNode> {
        return ProjectScanner().scanProject(project)
    }
}