package net.gmmhub.traefik

import org.junit.Assert.assertEquals
import org.junit.Test

class TraefikSettingsTest {
    @Test
    fun `sends the shared language server settings layout`() {
        val settings = TraefikSettings()
        settings.expiryWarningDays = 14
        val config = settings.asLspConfiguration("2.11", false)
        assertEquals("2.11", config["version"])
        assertEquals(mapOf("enable" to true), config["validate"])
        assertEquals(mapOf("diagnostics" to true, "expiryWarningDays" to 14), config["certificates"])
        assertEquals(mapOf("codeLens" to false), config["certView"])
    }
}
