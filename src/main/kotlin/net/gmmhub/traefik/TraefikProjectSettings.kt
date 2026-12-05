package net.gmmhub.traefik

import com.intellij.openapi.components.BaseState
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.SimplePersistentStateComponent
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import com.intellij.openapi.components.service
import com.intellij.openapi.project.Project

@Service(Service.Level.PROJECT)
@State(name = "TraefikProjectSettings", storages = [Storage("gmm-traefik.xml")])
class TraefikProjectSettings : SimplePersistentStateComponent<TraefikProjectSettings.ProjectState>(ProjectState()) {
    class ProjectState : BaseState() { var version by string() }

    var version: String
        get() = state.version?.takeIf { it in TraefikSettings.SUPPORTED_VERSIONS } ?: TraefikSettings.DEFAULT_VERSION
        set(value) { state.version = value.takeIf { it in TraefikSettings.SUPPORTED_VERSIONS } }

    fun asLspConfiguration(certViewInstalled: Boolean): Map<String, Any> =
        TraefikSettings.getInstance().asLspConfiguration(version, certViewInstalled)

    companion object {
        fun getInstance(project: Project): TraefikProjectSettings = project.service()
    }
}
