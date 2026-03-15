package com.github.virenkeswani.codescraper.startup



import com.intellij.openapi.application.EDT
import com.intellij.openapi.diagnostic.thisLogger
import com.intellij.openapi.project.Project
import com.intellij.openapi.startup.ProjectActivity
import com.intellij.openapi.ui.Messages
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MyProjectActivity : ProjectActivity {
    override suspend fun execute(project: Project) {
        // Switch from the background thread to the UI Thread (EDT)
        withContext(Dispatchers.EDT) {
            Messages.showInfoMessage(
                project,
                "CodeScraper is officially running on the UI thread!",
                "Success"
            )

            thisLogger().warn("Don't forget to remove all non-needed sample code files with their corresponding registration entries in `plugin.xml`.")

        }
    }
}
