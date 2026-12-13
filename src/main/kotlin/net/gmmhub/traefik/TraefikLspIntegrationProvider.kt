package net.gmmhub.traefik

import com.google.gson.JsonPrimitive
import com.intellij.execution.configurations.GeneralCommandLine
import com.intellij.notification.NotificationAction
import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import com.intellij.openapi.extensions.PluginAware
import com.intellij.openapi.extensions.PluginDescriptor
import com.intellij.openapi.options.ShowSettingsUtil
import com.intellij.openapi.project.Project
import com.intellij.openapi.project.ProjectManager
import com.intellij.openapi.util.Key
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.platform.lsp.api.LspClient
import com.intellij.platform.lsp.api.LspClientManager
import com.intellij.platform.lsp.api.LspIntegrationProvider
import com.intellij.platform.lsp.api.ProjectWideLspClientDescriptor
import com.intellij.platform.lsp.api.customization.LspCodeLensCustomizer
import com.intellij.platform.lsp.api.customization.LspCodeLensSupport
import com.intellij.platform.lsp.api.customization.LspCommandsCustomizer
import com.intellij.platform.lsp.api.customization.LspCommandsSupport
import com.intellij.platform.lsp.api.customization.LspCustomization
import net.gmmhub.traefik.rating.RatingPrompt
import org.eclipse.lsp4j.CodeLens
import org.eclipse.lsp4j.Command
import org.eclipse.lsp4j.ConfigurationItem
import java.awt.event.MouseEvent
import java.io.File
import java.nio.file.Path

class TraefikLspIntegrationProvider : LspIntegrationProvider, PluginAware {
    private lateinit var plugin: PluginDescriptor

    override fun setPluginDescriptor(pluginDescriptor: PluginDescriptor) { plugin = pluginDescriptor }

    override fun fileOpened(project: Project, file: VirtualFile, clientStarter: LspIntegrationProvider.LspClientStarter) {
        if (!TraefikFiles.isTraefikConfig(file)) return
        when (val node = TraefikExecutables.resolve("node", TraefikSettings.getInstance().nodePath)) {
            is ExecutableLookup.Found -> {
                clientStarter.ensureClientStarted(
                    TraefikLspClientDescriptor(project, node.executable, TraefikPlugin.serverScript(plugin.pluginPath)),
                )
                RatingPrompt.getInstance().onSuccessfulUse(project)
            }
            is ExecutableLookup.ConfiguredPathInvalid -> notifyNodeUnavailable(project, "The configured Node.js executable <code>${node.path}</code> is not executable.")
            ExecutableLookup.NotOnPath -> notifyNodeUnavailable(project, "Node.js 22 or newer was not found on PATH.")
        }
    }

    private fun notifyNodeUnavailable(project: Project, reason: String) {
        if (project.getUserData(NODE_WARNING_SHOWN) == true) return
        project.putUserData(NODE_WARNING_SHOWN, true)
        NotificationGroupManager.getInstance().getNotificationGroup("Traefik Config (GMM)")
            .createNotification("Traefik language server unavailable", "$reason Configure Node.js to enable validation, completion, hover and outline.", NotificationType.WARNING)
            .addAction(NotificationAction.createSimpleExpiring("Configure Node.js…") {
                ShowSettingsUtil.getInstance().showSettingsDialog(project, TraefikConfigurable::class.java)
            }).notify(project)
    }

    companion object {
        private val NODE_WARNING_SHOWN = Key.create<Boolean>("traefik.node.warning.shown")
        fun resetNodeWarnings() = ProjectManager.getInstance().openProjects.forEach { it.putUserData(NODE_WARNING_SHOWN, null) }
        fun restart(project: Project) {
            project.putUserData(NODE_WARNING_SHOWN, null)
            LspClientManager.getInstance(project).stopAndRestartClientsIfNeeded(TraefikLspIntegrationProvider::class.java)
        }
    }
}

private class TraefikLspClientDescriptor(
    project: Project,
    private val node: File,
    private val serverScript: Path,
) : ProjectWideLspClientDescriptor(project, "Traefik Config") {
    override fun isSupportedFile(file: VirtualFile): Boolean = TraefikFiles.isTraefikConfig(file)
    override fun createCommandLine(): GeneralCommandLine = GeneralCommandLine(node.path, serverScript.toString(), "--stdio")
    override fun getLanguageId(file: VirtualFile): String = if (file.extension.equals("toml", true)) "toml" else "yaml"
    override fun getWorkspaceConfiguration(item: ConfigurationItem): Any? =
        if (item.section == "traefik") TraefikProjectSettings.getInstance(project).asLspConfiguration(TraefikCertView.isInstalled()) else null

    override val lspCustomization: LspCustomization = object : LspCustomization() {
        override val codeLensCustomizer: LspCodeLensCustomizer = object : LspCodeLensSupport() {
            override fun shouldDisplayCodeLens(file: VirtualFile, codeLens: CodeLens): Boolean =
                codeLens.command?.command != TraefikCertView.OPEN_COMMAND || TraefikCertView.isInstalled()

            override fun codeLensClicked(lspClient: LspClient, contextFile: VirtualFile, command: Command, mouseEvent: MouseEvent?) {
                if (!openInCertView(command)) super.codeLensClicked(lspClient, contextFile, command, mouseEvent)
            }
        }
        override val commandsCustomizer: LspCommandsCustomizer = object : LspCommandsSupport() {
            override fun executeCommand(lspClient: LspClient, contextFile: VirtualFile, command: Command) {
                if (!openInCertView(command)) super.executeCommand(lspClient, contextFile, command)
            }
        }
    }

    private fun openInCertView(command: Command): Boolean {
        if (command.command != TraefikCertView.OPEN_COMMAND) return false
        val raw = command.arguments?.firstOrNull()?.let { (it as? JsonPrimitive)?.asString ?: it.toString().trim('"') } ?: return true
        TraefikCertView.open(project, raw)
        return true
    }
}
