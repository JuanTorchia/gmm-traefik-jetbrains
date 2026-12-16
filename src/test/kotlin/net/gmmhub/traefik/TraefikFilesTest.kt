package net.gmmhub.traefik

import com.intellij.openapi.util.io.FileUtil
import com.intellij.openapi.vfs.LocalFileSystem
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import java.io.File

class TraefikFilesTest : BasePlatformTestCase() {
    private lateinit var root: File

    override fun setUp() {
        super.setUp()
        root = FileUtil.createTempDirectory("traefik-files", null)
    }

    override fun tearDown() {
        try { FileUtil.delete(root) } finally { super.tearDown() }
    }

    fun `test recognizes Traefik and leaves unrelated YAML alone`() {
        assertTrue(TraefikFiles.isTraefikConfig(localFile("traefik.yml", "api:\n  dashboard: true\n")))
        assertTrue(TraefikFiles.isTraefikConfig(localFile("docker-compose.yml", "labels:\n  traefik.enable: true\n")))
        assertFalse(TraefikFiles.isTraefikConfig(localFile("compose.yml", "services:\n  app:\n    image: nginx\n")))
        assertFalse(TraefikFiles.isTraefikConfig(localFile("deployment.yml", "apiVersion: apps/v1\nkind: Deployment\n")))
        assertTrue(TraefikFiles.isTraefikConfig(localFile("docker-stack.yml", "services:\n  web:\n    deploy:\n      labels:\n        - \"traefik.enable=true\"\n")))
        assertTrue(TraefikFiles.isTraefikConfig(localFile("app.stack.yaml", "services:\n  web:\n    deploy:\n      labels:\n        traefik.enable: true\n")))
        assertFalse(TraefikFiles.isTraefikConfig(localFile("stack.yml", "services:\n  web:\n    image: nginx\n")))
    }

    fun `test opens Kubernetes Gateway provider configurations in YAML and TOML`() {
        val yaml = "providers:\n  kubernetesGateway:\n    labelSelector: app=web\n    gatewayClass: prod\n"
        val toml = "[providers.kubernetesGateway]\nlabelSelector = \"app=web\"\n"
        assertTrue(TraefikFiles.isTraefikConfig(localFile("traefik.yml", yaml)))
        assertTrue(TraefikFiles.isTraefikConfig(localFile("traefik.toml", toml)))
        assertFalse(TraefikFiles.isTraefikConfig(localFile("unrelated.toml", toml)))
    }

    private fun localFile(name: String, text: String) = File(root, name).also { it.writeText(text) }.let {
        LocalFileSystem.getInstance().refreshAndFindFileByIoFile(it)!!
    }
}
