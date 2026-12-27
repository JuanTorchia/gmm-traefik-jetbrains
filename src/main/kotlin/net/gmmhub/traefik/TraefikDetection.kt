package net.gmmhub.traefik

/** Detection mirrors gmm-traefik-vscode and never claims unrelated YAML. */
internal object TraefikDetection {
    private val staticNames = setOf("traefik.yml", "traefik.yaml", "traefik.toml")
    private val composeName = Regex("^(?:(?:docker-)?compose[^/]*|(?:docker-)?stack(?:[._-][^/]*)?|[^/]+\\.(?:docker-)?stack)\\.ya?ml$", RegexOption.IGNORE_CASE)
    private val composeLabels = Regex("^\\s*labels\\s*:", RegexOption.MULTILINE)
    private val label = Regex("^\\s*(?:-\\s*)?[\"']?traefik\\.", setOf(RegexOption.IGNORE_CASE, RegexOption.MULTILINE))
    private val traefikImage = Regex("\\bimage[\"']?\\s*:.*traefik", RegexOption.IGNORE_CASE)
    private val command = Regex("\\bcommand[\"']?\\s*:")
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
    private val dynamicSections = mapOf(
        "http" to "routers|services|middlewares|serversTransports",
        "tcp" to "routers|services|middlewares|serversTransports",
        "udp" to "routers|services",
        "tls" to "certificates|options|stores",
    )
    private val dynamicRoot = Regex("^([\"']?)(http|tcp|udp|tls)\\1\\s*:(?=\\s|$)(.*)$")
    private val flowSection = dynamicSections.mapValues { (_, names) -> Regex("^\\s*\\{\\s*([\"']?)(?:$names)\\1\\s*:") }
    private val blockSection = dynamicSections.mapValues { (_, names) -> Regex("^\\s+([\"']?)(?:$names)\\1\\s*:\\s*(?:[{\\[&*#].*)?$") }
    private val goTemplate = Regex("\\{\\{[\\s\\S]*?\\}\\}")
    private val dynamicToml = Regex("\\[(?:http|tcp|udp)\\.(?:routers|services|middlewares|serverstransports)\\.", RegexOption.IGNORE_CASE)

    fun matchesByName(name: String): Boolean {
        val lower = name.lowercase()
        return lower in staticNames || composeName.matches(lower) || lower.endsWith(".yml") || lower.endsWith(".yaml") || lower.endsWith(".toml")
    }

    fun isTraefik(name: String, text: String): Boolean {
        val lower = name.lowercase()
        if (lower in staticNames) return true
        if (composeName.matches(lower) && isTraefikCompose(text)) return true
        if (crd.containsMatchIn(text) && crdKind.containsMatchIn(text)) return true
        if (yamlDocumentBoundary.split(text).any { gatewayApi.containsMatchIn(it) && gatewayKind.containsMatchIn(it) }) return true
        return dynamicToml.containsMatchIn(text) || isDynamicYaml(text)
    }

    /** A Traefik section must be a direct child of its root key; the same words elsewhere belong to other tools. */
    private fun isDynamicYaml(text: String): Boolean {
        var root: String? = null
        var childIndent = Int.MAX_VALUE
        for (line in goTemplate.replace(text, "").lineSequence()) {
            val indent = line.indexOfFirst { !it.isWhitespace() }
            if (indent < 0 || line[indent] == '#') continue
            if (indent == 0) {
                val match = dynamicRoot.find(line)
                root = match?.groupValues?.get(2)
                childIndent = Int.MAX_VALUE
                if (match != null && flowSection.getValue(match.groupValues[2]).containsMatchIn(match.groupValues[3])) return true
            } else if (root != null && indent <= childIndent) {
                childIndent = indent
                if (blockSection.getValue(root).containsMatchIn(line)) return true
            }
        }
        return false
    }

    private fun isTraefikCompose(text: String): Boolean =
        !kubernetesApiVersion.containsMatchIn(text) &&
            ((composeLabels.containsMatchIn(text) && label.containsMatchIn(text)) ||
                (traefikImage.containsMatchIn(text) && command.containsMatchIn(text)))
}
