package net.gmmhub.traefik

import java.nio.file.Path

internal object TraefikPlugin {
    fun serverScript(pluginHome: Path): Path = pluginHome.resolve("language-server/server.js")
}
