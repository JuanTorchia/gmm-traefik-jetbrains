package net.gmmhub.traefik

/** Detection mirrors gmm-traefik-vscode and never claims unrelated YAML. */
internal object TraefikDetection {
    private val staticNames = setOf("traefik.yml", "traefik.yaml", "traefik.toml")
    private val composeName = Regex("^(?:(?:docker-)?compose[^/]*|(?:docker-)?stack(?:[._-][^/]*)?|[^/]+\\.(?:docker-)?stack)\\.ya?ml$", RegexOption.IGNORE_CASE)
    private val composeLabels = Regex("^\\s*labels\\s*:", RegexOption.MULTILINE)
    private val label = Regex("^\\s*(?:-\\s*)?[\"']?traefik\\.", setOf(RegexOption.IGNORE_CASE, RegexOption.MULTILINE))
    private val kubernetesApiVersion = Regex("^\\s*apiVersion\\s*:", RegexOption.MULTILINE)
    private val crd = Regex("apiVersion:\\s*traefik\\.io/", RegexOption.IGNORE_CASE)
    private val crdKind = Regex("kind:\\s*(?:IngressRoute|Middleware|IngressRouteTCP|MiddlewareTCP|IngressRouteUDP)\\b", RegexOption.IGNORE_CASE)
    private val yamlDocumentBoundary = Regex("^(?:---|\\.\\.\\.)(?:[ \\t]+#[^\\r\\n]*)?[ \\t]*\\r?$", RegexOption.MULTILINE)
    private val gatewayApi = Regex(
        "^[ \\t]*apiVersion[ \\t]*:[ \\t]*(?:\"gateway\\.networking\\.k8s\\.io/(?:v1|v1beta1)\"|'gateway\\.networking\\.k8s\\.io/(?:v1|v1beta1)'|gateway\\.networking\\.k8s\\.io/(?:v1|v1beta1))(?:[ \\t]+#[^\\r\\n]*)?[ \\t]*\\r?$",
        setOf(RegexOption.IGNORE_CASE, RegexOption.MULTILINE),
    )
    private val gatewayKind = Regex(
        "^[ \\t]*kind[ \\t]*:[ \\t]*(?:\"(?:GatewayClass|Gateway|HTTPRoute|GRPCRoute|TLSRoute|ReferenceGrant|BackendTLSPolicy)\"|'(?:GatewayClass|Gateway|HTTPRoute|GRPCRoute|TLSRoute|ReferenceGrant|BackendTLSPolicy)'|(?:GatewayClass|Gateway|HTTPRoute|GRPCRoute|TLSRoute|ReferenceGrant|BackendTLSPolicy))(?:[ \\t]+#[^\\r\\n]*)?[ \\t]*\\r?$",
        setOf(RegexOption.IGNORE_CASE, RegexOption.MULTILINE),
    )
    private val dynamicRoot = Regex("^(?:http|tcp|udp|tls):\\s*$", RegexOption.MULTILINE)
    private val dynamicSection = Regex("^\\s+(?:routers|services|middlewares|serversTransports|certificates|options):\\s*$", RegexOption.MULTILINE)
    private val dynamicToml = Regex("\\[(?:http|tcp|udp)\\.(?:routers|services|middlewares|serverstransports)\\.", RegexOption.IGNORE_CASE)

    fun matchesByName(name: String): Boolean {
        val lower = name.lowercase()
        return lower in staticNames || composeName.matches(lower) || lower.endsWith(".yml") || lower.endsWith(".yaml") || lower.endsWith(".toml")
    }

    fun isTraefik(name: String, text: String): Boolean {
        val lower = name.lowercase()
        if (lower in staticNames) return true
        if (composeName.matches(lower) && isComposeWithTraefikLabels(text)) return true
        if (crd.containsMatchIn(text) && crdKind.containsMatchIn(text)) return true
        if (yamlDocumentBoundary.split(text).any { gatewayApi.containsMatchIn(it) && gatewayKind.containsMatchIn(it) }) return true
        return dynamicToml.containsMatchIn(text) || (dynamicRoot.containsMatchIn(text) && dynamicSection.containsMatchIn(text))
    }

    private fun isComposeWithTraefikLabels(text: String): Boolean =
        !kubernetesApiVersion.containsMatchIn(text) && composeLabels.containsMatchIn(text) && label.containsMatchIn(text)
}
