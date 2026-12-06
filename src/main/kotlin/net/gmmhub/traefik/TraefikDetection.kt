package net.gmmhub.traefik

/** Detection mirrors gmm-traefik-vscode and never claims unrelated YAML. */
internal object TraefikDetection {
    private val staticNames = setOf("traefik.yml", "traefik.yaml", "traefik.toml")
    private val composeName = Regex("^(?:docker-)?compose.*\\.ya?ml$", RegexOption.IGNORE_CASE)
    private val label = Regex("(?:^|[\\s\\\"'-])traefik\\.", setOf(RegexOption.IGNORE_CASE, RegexOption.MULTILINE))
    private val crd = Regex("apiVersion:\\s*traefik\\.io/", RegexOption.IGNORE_CASE)
    private val crdKind = Regex("kind:\\s*(?:IngressRoute|Middleware|IngressRouteTCP|MiddlewareTCP|IngressRouteUDP)\\b", RegexOption.IGNORE_CASE)
    private val gatewayApi = Regex("^\\s*apiVersion\\s*:\\s*gateway\\.networking\\.k8s\\.io/(?:v1|v1beta1)\\s*$", setOf(RegexOption.IGNORE_CASE, RegexOption.MULTILINE))
    private val gatewayKind = Regex("^\\s*kind\\s*:\\s*(?:GatewayClass|Gateway|HTTPRoute|GRPCRoute|TLSRoute|ReferenceGrant|BackendTLSPolicy)\\s*$", setOf(RegexOption.IGNORE_CASE, RegexOption.MULTILINE))
    private val dynamicRoot = Regex("^(?:http|tcp|udp|tls):\\s*$", RegexOption.MULTILINE)
    private val dynamicSection = Regex("^\\s+(?:routers|services|middlewares|certificates|options):\\s*$", RegexOption.MULTILINE)
    private val dynamicToml = Regex("\\[(?:http|tcp|udp)\\.(?:routers|services|middlewares)\\.", RegexOption.IGNORE_CASE)

    fun matchesByName(name: String): Boolean {
        val lower = name.lowercase()
        return lower in staticNames || composeName.matches(lower) || lower.endsWith(".yml") || lower.endsWith(".yaml") || lower.endsWith(".toml")
    }

    fun isTraefik(name: String, text: String): Boolean {
        val lower = name.lowercase()
        if (lower in staticNames) return true
        if (composeName.matches(lower)) return label.containsMatchIn(text)
        if (crd.containsMatchIn(text) && crdKind.containsMatchIn(text)) return true
        if (gatewayApi.containsMatchIn(text) && gatewayKind.containsMatchIn(text)) return true
        return dynamicToml.containsMatchIn(text) || (dynamicRoot.containsMatchIn(text) && dynamicSection.containsMatchIn(text))
    }
}
