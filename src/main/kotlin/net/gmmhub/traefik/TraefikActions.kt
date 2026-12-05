package net.gmmhub.traefik

import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.project.DumbAwareAction
import com.intellij.openapi.ui.popup.JBPopupFactory
import com.intellij.ui.dsl.listCellRenderer.textListCellRenderer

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
