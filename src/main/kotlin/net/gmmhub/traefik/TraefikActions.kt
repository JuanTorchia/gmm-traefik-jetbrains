package net.gmmhub.traefik

import com.intellij.ide.BrowserUtil
import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.project.DumbAwareAction
import com.intellij.openapi.ui.popup.JBPopupFactory
import com.intellij.ui.dsl.listCellRenderer.textListCellRenderer
import net.gmmhub.traefik.rating.RatingPrompt

class TraefikSelectVersionAction : DumbAwareAction() {
    override fun actionPerformed(event: AnActionEvent) {
        val project = event.project ?: return
        val settings = TraefikProjectSettings.getInstance(project)
        JBPopupFactory.getInstance().createPopupChooserBuilder(TraefikSettings.SUPPORTED_VERSIONS.keys.toList())
            .setTitle("Traefik Reference Version")
            .setRenderer(textListCellRenderer { TraefikSettings.SUPPORTED_VERSIONS[it] ?: it })
            .setSelectedValue(settings.version, true)
            .setItemChosenCallback {
                settings.version = it
                TraefikLspIntegrationProvider.restart(project)
            }
            .createPopup().showCenteredInCurrentWindow(project)
    }
}

class TraefikRestartServerAction : DumbAwareAction() {
    override fun actionPerformed(event: AnActionEvent) { event.project?.let(TraefikLspIntegrationProvider::restart) }
}

class TraefikGitHubLinksAction : DumbAwareAction() {
    private val links = linkedMapOf(
        "Star on GitHub" to RatingPrompt.REPO_URL,
        "Report an issue" to "${RatingPrompt.REPO_URL}/issues/new/choose",
        "Ask in Discussions" to "${RatingPrompt.REPO_URL}/discussions",
    )

    override fun getActionUpdateThread() = ActionUpdateThread.BGT

    override fun actionPerformed(event: AnActionEvent) {
        JBPopupFactory.getInstance()
            .createPopupChooserBuilder(links.keys.toList())
            .setTitle("Traefik Config (GMM) on GitHub")
            .setItemChosenCallback { BrowserUtil.browse(links.getValue(it)) }
            .createPopup()
            .showInBestPositionFor(event.dataContext)
    }
}
