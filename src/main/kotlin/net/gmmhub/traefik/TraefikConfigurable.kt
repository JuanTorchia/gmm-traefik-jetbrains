package net.gmmhub.traefik

import com.intellij.openapi.fileChooser.FileChooserDescriptorFactory
import com.intellij.openapi.options.BoundConfigurable
import com.intellij.openapi.project.Project
import com.intellij.openapi.project.ProjectManager
import com.intellij.openapi.ui.DialogPanel
import com.intellij.ui.dsl.builder.AlignX
import com.intellij.ui.dsl.builder.bindIntText
import com.intellij.ui.dsl.builder.bindItem
import com.intellij.ui.dsl.builder.bindSelected
import com.intellij.ui.dsl.builder.bindText
import com.intellij.ui.dsl.builder.panel
import com.intellij.ui.dsl.listCellRenderer.textListCellRenderer

class TraefikConfigurable(private val project: Project) : BoundConfigurable("Traefik Config") {
    private val settings = TraefikSettings.getInstance()
    private val projectSettings = TraefikProjectSettings.getInstance(project)

    override fun createPanel(): DialogPanel = panel {
        if (!project.isDefault) {
            group("This Project") {
                row("Traefik version:") {
                    comboBox(
                        TraefikSettings.SUPPORTED_VERSIONS.keys,
                        textListCellRenderer { TraefikSettings.SUPPORTED_VERSIONS[it] ?: it },
                    ).bindItem(
                        { projectSettings.version },
                        { projectSettings.version = it ?: TraefikSettings.DEFAULT_VERSION },
                    ).comment("Stored in <code>.idea/gmm-traefik.xml</code> so the team shares the reference version.")
                }
            }
        }
        group("All Projects") {
            row("Node.js executable:") {
                textFieldWithBrowseButton(
                    FileChooserDescriptorFactory.createSingleFileNoJarsDescriptor().withTitle("Select Node.js Executable"),
                ).bindText(settings::nodePath).align(AlignX.FILL)
                    .comment("Leave empty to use <code>node</code> from PATH. Node.js 24+ runs the bundled language server.")
            }
            row { checkBox("Validate Traefik configuration").bindSelected(settings::validationEnabled) }
            row { checkBox("Check TLS settings").bindSelected(settings::tlsLintEnabled) }
            row { checkBox("Report conservative security findings").bindSelected(settings::securityLintEnabled) }
            row { checkBox("Inspect file certificates and keys").bindSelected(settings::certificateDiagnostics) }
            indent {
                row("Warn days before expiry:") { intTextField(0..3650).bindIntText(settings::expiryWarningDays) }
            }
            row { checkBox("Complete Traefik keys and label segments").bindSelected(settings::completionEnabled) }
            row {
                checkBox("Show Open in CertView above file certificates").bindSelected(settings::certViewCodeLens)
                    .comment(if (TraefikCertView.isInstalled()) "Uses the installed CertView X.509 plugin." else "Needs the optional CertView X.509 plugin.")
            }
        }
    }

    override fun apply() {
        super.apply()
        TraefikLspIntegrationProvider.resetNodeWarnings()
        ProjectManager.getInstance().openProjects.forEach(TraefikLspIntegrationProvider::restart)
    }
}
