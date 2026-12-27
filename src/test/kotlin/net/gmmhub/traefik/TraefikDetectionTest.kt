package net.gmmhub.traefik

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TraefikDetectionTest {
    @Test
    fun `recognizes Gateway API comments quotes and document separators`() {
        val variants = listOf(
            "apiVersion: gateway.networking.k8s.io/v1\nkind: Gateway\n",
            "apiVersion: gateway.networking.k8s.io/v1\nkind: Gateway # entry\n",
            "apiVersion: gateway.networking.k8s.io/v1 # version\nkind: Gateway\n",
            "apiVersion: gateway.networking.k8s.io/v1 # version\nkind: Gateway # entry\n",
            "--- # document start\napiVersion: \"gateway.networking.k8s.io/v1\" # version\nkind: \"Gateway\" # entry\n... # document end\n",
            "---\napiVersion: 'gateway.networking.k8s.io/v1' # version\nkind: 'HTTPRoute' # route\n",
        )
        variants.forEachIndexed { index, yaml -> assertTrue("variant $index", TraefikDetection.isTraefik("gateway.yml", yaml)) }
    }

    @Test
    fun `does not claim Gateway lookalikes`() {
        val controls = listOf(
            "# apiVersion: gateway.networking.k8s.io/v1\n# kind: Gateway\n",
            "apiVersion: gateway.example.io/v1\nkind: Gateway\n",
            "apiVersion: \"gateway.networking.k8s.io/v1#preview\"\nkind: Gateway\n",
            "apiVersion: gateway.networking.k8s.io/v1\nkind: \"Gateway#preview\"\n",
            "apiVersion: gateway.networking.k8s.io/v1\nkind: Gateway#entry\n",
            "apiVersion: gateway.networking.k8s.io/v1\n---\nkind: Gateway\n",
        )
        controls.forEachIndexed { index, yaml -> assertFalse("control $index", TraefikDetection.isTraefik("gateway.yml", yaml)) }
    }

    @Test
    fun `recognizes Swarm stack files with Traefik labels and ignores non-Compose YAML`() {
        val stack = "services:\n  web:\n    image: traefik/whoami\n    deploy:\n      labels:\n        - \"traefik.http.routers.web.rule=Host(`example.com`)\"\n"
        listOf(
            "docker-stack.yml",
            "docker-stack.yaml",
            "docker-stack.prod.yml",
            "stack.yml",
            "stack.yaml",
            "stack-prod.yaml",
            "app.stack.yml",
            "app.stack.yaml",
            "app.docker-stack.yml",
            "app.docker-stack.yaml",
        ).forEach { name ->
            assertTrue(name, TraefikDetection.isTraefik(name, stack))
        }
        assertFalse(TraefikDetection.isTraefik("docker-stack.yml", "services:\n  web:\n    image: nginx\n"))
        assertFalse(TraefikDetection.isTraefik("stack.yml", "resolver: lts-22.0\npackages:\n  - .\n"))
        assertFalse(TraefikDetection.isTraefik("stack.yml", "domains:\n  - traefik.example.com\n"))
        assertFalse(TraefikDetection.isTraefik("stack.yml", "apiVersion: apps/v1\nkind: Deployment\nmetadata:\n  labels:\n    traefik.example/role: proxy\n"))
        assertTrue(TraefikDetection.isTraefik("stack.yml", "apiVersion: traefik.io/v1alpha1\nkind: IngressRoute\n"))
        assertFalse(TraefikDetection.isTraefik("stackdriver.yml", stack))
        assertTrue(TraefikDetection.isTraefik("transports.yml", "http:\n  serversTransports:\n    mtls:\n      serverName: backend.internal\n"))
        assertTrue(TraefikDetection.isTraefik("transports.toml", "[http.serversTransports.mtls]\nserverName = \"backend.internal\"\n"))
    }

    @Test
    fun `recognizes Compose services that run Traefik with a command and no labels`() {
        val compose = "services:\n  proxy:\n    image: traefik:v3.8\n    command:\n      - --providers.docker=true\n"
        listOf("docker-compose.yml", "compose.yaml", "stack.yml").forEach { assertTrue(it, TraefikDetection.isTraefik(it, compose)) }
        assertTrue(TraefikDetection.isTraefik("compose.yml", "services: { proxy: { \"image\": \"traefik\", \"command\": [\"--api\"] } }\n"))
        assertFalse(TraefikDetection.isTraefik("config.yml", compose))
        assertFalse(TraefikDetection.isTraefik("compose.yml", compose.replace("traefik:v3.8", "nginx")))
        assertFalse(TraefikDetection.isTraefik("compose.yml", "services:\n  proxy:\n    image: traefik:v3.8\n"))
        assertFalse(TraefikDetection.isTraefik("stack.yml", "apiVersion: apps/v1\nkind: Deployment\nspec:\n  image: traefik:v3.8\n  command: [traefik]\n"))
    }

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
    fun `does not claim YAML that belongs to other tools`() {
        val homeAssistant = "http:\n  use_x_forwarded_for: true\n  trusted_proxies:\n    - 127.0.0.1\n\ninput_select:\n  mode:\n    options:\n      - Home\n"
        val nuclei = "id: panel\ninfo:\n  metadata:\n    services:\n      - admin\nhttp:\n  - method: GET\n    path:\n      - \"{{BaseURL}}/admin\"\n"
        listOf(
            homeAssistant,
            nuclei,
            "http:\n  client:\n    services:\n      a: 1\n",
            "http:\n  port: 80\n---\n  routers:\n    a: 1\n",
            "tls:\n  enabled: true\n  # options:\n",
            "http:\n  options:\n    a: 1\n",
            "http:\n  services: 5\n",
        ).forEach { assertFalse(it, TraefikDetection.isTraefik("configuration.yaml", it)) }
    }

    @Test
    fun `recognizes sections that hang from their root key`() {
        listOf(
            "http:\r\n  services:\r\n    a: {}\r\n",
            "http: # comment\n    # comment\n  middlewares: # comment\n    a: {}\n",
            "tcp:\n  routers:\n    a: {}\n",
            "udp:\n  services:\n    a: {}\n",
            "tls:\n  certificates:\n  - certFile: a.pem\n",
            "tls:\n  options:\n    default: {}\n",
            "tls:\n  stores:\n    default: {}\n",
            "http:\n{{- if .Values.enabled }}\n  {{- /* note\nmore */}}\n  routers:\n    a: {}\n{{- end }}\n",
            "\"http\":\n  'routers':\n    a: {}\n",
            "http: { routers: { a: {} } }\n",
        ).forEach { assertTrue(it, TraefikDetection.isTraefik("dynamic.yml", it)) }
    }

    @Test
    fun `limits candidate names to structured configuration`() {
        listOf("traefik.yml", "traefik.yaml", "traefik.toml", "docker-compose.prod.yml", "dynamic.yml").forEach {
            assertTrue(it, TraefikDetection.matchesByName(it))
        }
        listOf("notes.txt", "nginx.conf", "certificate.pem").forEach { assertFalse(it, TraefikDetection.matchesByName(it)) }
    }
}
