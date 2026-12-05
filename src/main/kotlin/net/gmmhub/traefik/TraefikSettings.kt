package net.gmmhub.traefik

import com.intellij.openapi.components.BaseState
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.SimplePersistentStateComponent
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import com.intellij.openapi.components.service

@Service(Service.Level.APP)
@State(name = "TraefikSettings", storages = [Storage("gmm-traefik.xml")])
class TraefikSettings : SimplePersistentStateComponent<TraefikSettings.SettingsState>(SettingsState()) {
    class SettingsState : BaseState() {
        var nodePath by string()
        var validationEnabled by property(true)
        var tlsLintEnabled by property(true)
        var securityLintEnabled by property(true)
        var certificateDiagnostics by property(true)
        var expiryWarningDays by property(30)
        var completionEnabled by property(true)
        var certViewCodeLens by property(true)
    }

    var nodePath: String
        get() = state.nodePath.orEmpty()
        set(value) { state.nodePath = value.trim().ifEmpty { null } }
    var validationEnabled: Boolean
        get() = state.validationEnabled
        set(value) { state.validationEnabled = value }
    var tlsLintEnabled: Boolean
        get() = state.tlsLintEnabled
        set(value) { state.tlsLintEnabled = value }
    var securityLintEnabled: Boolean
        get() = state.securityLintEnabled
        set(value) { state.securityLintEnabled = value }
    var certificateDiagnostics: Boolean
        get() = state.certificateDiagnostics
        set(value) { state.certificateDiagnostics = value }
    var expiryWarningDays: Int
        get() = state.expiryWarningDays.coerceAtLeast(0)
        set(value) { state.expiryWarningDays = value.coerceAtLeast(0) }
    var completionEnabled: Boolean
        get() = state.completionEnabled
        set(value) { state.completionEnabled = value }
    var certViewCodeLens: Boolean
        get() = state.certViewCodeLens
        set(value) { state.certViewCodeLens = value }

    fun asLspConfiguration(version: String, certViewInstalled: Boolean): Map<String, Any> = mapOf(
        "version" to version,
        "validate" to mapOf("enable" to validationEnabled),
        "tls" to mapOf("lint" to mapOf("enable" to tlsLintEnabled)),
        "security" to mapOf("lint" to mapOf("enable" to securityLintEnabled)),
        "certificates" to mapOf("diagnostics" to certificateDiagnostics, "expiryWarningDays" to expiryWarningDays),
        "completion" to mapOf("enable" to completionEnabled),
        "certView" to mapOf("codeLens" to (certViewCodeLens && certViewInstalled)),
    )

    companion object {
        const val DEFAULT_VERSION = "3.8"
        val SUPPORTED_VERSIONS: Map<String, String> = linkedMapOf(
            "3.8" to "Traefik 3.8",
            "2.11" to "Traefik 2.11",
        )

        fun getInstance(): TraefikSettings = service()
    }
}
