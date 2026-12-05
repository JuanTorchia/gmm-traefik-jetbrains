package net.gmmhub.traefik

import com.intellij.ide.plugins.PluginManagerCore
import com.intellij.openapi.extensions.PluginId
import com.intellij.openapi.fileEditor.FileEditorManager
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.LocalFileSystem
import java.net.URI
import java.nio.file.Path

/** Opens the certificates traefik references in the CertView X.509 plugin, when it is installed. */
internal object TraefikCertView {
    /** Command of the server's Open in CertView CodeLens; its argument is a path or file URI. */
    const val OPEN_COMMAND = "traefik.openInCertView"

    private val PLUGIN_ID = PluginId.getId("com.architect.certviewer")
    private const val EDITOR_TYPE_ID = "x509-certificate-viewer"

    // VS Code renders `$(shield)` as an icon; the IDE would show it as text.
    private val CODICON = Regex("""\$\([a-z-]+\)\s*""")

    fun isInstalled(): Boolean = PluginManagerCore.isPluginInstalled(PLUGIN_ID) && !PluginManagerCore.isDisabled(PLUGIN_ID)

    fun lensTitle(title: String): String = CODICON.replace(title, "")

    /** Opens the file at [uri] with CertView's viewer in front. Returns false when the file does not exist. */
    fun open(project: Project, uri: String): Boolean {
        val path = runCatching { if (uri.startsWith("file:")) Path.of(URI(uri)) else Path.of(uri) }.getOrNull() ?: return false
        val file = LocalFileSystem.getInstance().refreshAndFindFileByNioFile(path) ?: return false
        val editors = FileEditorManager.getInstance(project)
        editors.openFile(file, true)
        editors.setSelectedEditor(file, EDITOR_TYPE_ID)
        return true
    }
}
