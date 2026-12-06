package net.gmmhub.traefik

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TraefikDetectionTest {
    @Test
    fun `recognizes only relevant Traefik content`() {
        assertTrue(TraefikDetection.isTraefik("traefik.yml", "api:\n  dashboard: true\n"))
        assertTrue(TraefikDetection.isTraefik("docker-compose.yml", "labels:\n  - TRAEFIK.HTTP.ROUTERS.app.rule=Host(`example.com`)\n"))
        assertTrue(TraefikDetection.isTraefik("dynamic.yml", "http:\n  routers:\n    app: {}\n"))
        assertTrue(TraefikDetection.isTraefik("route.yml", "apiVersion: traefik.io/v1alpha1\nkind: IngressRoute\n"))
        assertTrue(TraefikDetection.isTraefik("gateway.yml", "apiVersion: gateway.networking.k8s.io/v1\nkind: HTTPRoute\n"))
        assertFalse(TraefikDetection.isTraefik("docker-compose.yml", "services:\n  app:\n    image: nginx\n"))
        assertFalse(TraefikDetection.isTraefik("config.yml", "http:\n  timeout: 30\n"))
        assertFalse(TraefikDetection.isTraefik("deployment.yml", "apiVersion: apps/v1\nkind: Deployment\n"))
    }

    @Test
    fun `limits candidate names to structured configuration`() {
        listOf("traefik.yml", "traefik.yaml", "traefik.toml", "docker-compose.prod.yml", "dynamic.yml").forEach {
            assertTrue(it, TraefikDetection.matchesByName(it))
        }
        listOf("notes.txt", "nginx.conf", "certificate.pem").forEach { assertFalse(it, TraefikDetection.matchesByName(it)) }
    }
}
