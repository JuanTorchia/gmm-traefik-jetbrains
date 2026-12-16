# Traefik Config (GMM) for JetBrains IDEs

[![JetBrains Marketplace](https://img.shields.io/jetbrains/plugin/v/37070?label=JetBrains%20Marketplace&logo=jetbrains)](https://plugins.jetbrains.com/plugin/37070-traefik-config-gmm-)
[![Downloads](https://img.shields.io/jetbrains/plugin/d/37070?label=Downloads)](https://plugins.jetbrains.com/plugin/37070-traefik-config-gmm-)
[![Build](https://github.com/JuanTorchia/gmm-traefik-jetbrains/actions/workflows/build.yml/badge.svg)](https://github.com/JuanTorchia/gmm-traefik-jetbrains/actions/workflows/build.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)
[![GitHub stars](https://img.shields.io/github/stars/JuanTorchia/gmm-traefik-jetbrains?style=social)](https://github.com/JuanTorchia/gmm-traefik-jetbrains)

**Traefik Proxy configuration support with a real language server, free.** Completion, official-reference hover,
diagnostics and structure for Traefik 2.11 and 3.8 static configuration, file-provider routing,
Docker/Compose/Swarm labels and Traefik Kubernetes CRDs.

The plugin bundles the same 0.4.3 language server as the
[Traefik Config (GMM) VS Code extension](https://marketplace.visualstudio.com/items?itemName=gmm.gmm-traefik-vscode).

Built and maintained by [Juan Torchia](https://github.com/JuanTorchia) as part of
[GMM Software Solutions](https://gmmhub.net/). Product page:
[gmmhub.net/products/traefik-jetbrains](https://gmmhub.net/products/traefik-jetbrains).

## Install

- [JetBrains Marketplace](https://plugins.jetbrains.com/plugin/37070-traefik-config-gmm-) — in the IDE, open **Settings → Plugins → Marketplace** and search for **Traefik Config (GMM)**.
- [GMM Hub product page](https://gmmhub.net/products/traefik-jetbrains?utm_source=github&utm_medium=readme&utm_campaign=traefik-jetbrains).
- Open source on [GitHub](https://github.com/JuanTorchia/gmm-traefik-jetbrains). If it helps you, a star helps others find it.
- VS Code sibling: [VS Code Marketplace](https://marketplace.visualstudio.com/items?itemName=gmm.gmm-traefik-vscode) or [Open VSX](https://open-vsx.org/extension/gmm/gmm-traefik-vscode).

Requires a JetBrains IDE based on **build 261.26222 or newer** (2026.1.4+) and Node.js **22 or newer** from PATH or the configured executable. IntelliJ IDEA and PyCharm are verified at the minimum and current platform lines; other IDEs with the platform LSP module are supported on the same build range.

## Feature guide and examples

| Feature | Try it in | Expected result |
| --- | --- | --- |
| Static diagnostics, hover and completion | [`examples/static/traefik.yml`](examples/static/traefik.yml) | Detects the intentionally exposed dashboard and explains official keys. |
| Kubernetes Gateway provider | [YAML](examples/gateway-provider/traefik.yml) · [TOML](examples/gateway-provider/traefik.toml) | Traefik 3.8 flags conflicting `gatewayClass` and `labelSelector` values and warns about legacy selectors. |
| Dynamic routers, references, structure and navigation | [`examples/dynamic/routes.yml`](examples/dynamic/routes.yml) | Lists router/service symbols and reports two unresolved references. |
| Docker/Compose/Swarm labels | [`examples/compose/docker-compose.yml`](examples/compose/docker-compose.yml) | Completes and validates each `traefik.*` label segment, including middleware options. |
| Traefik Kubernetes CRDs | [`examples/kubernetes/ingressroute.yml`](examples/kubernetes/ingressroute.yml) | Completes and validates `Middleware` fields in multi-document manifests. |
| Kubernetes Gateway API | [`examples/gateway-api/gateway.yml`](examples/gateway-api/gateway.yml) | Provides schema completion and flags the missing TLS certificate reference. |
| Certificate checks and CertView | [`examples/certificates/routes.yml`](examples/certificates/routes.yml) | Shows certificate metadata, safe key-mismatch diagnostics and CertView CodeLens. |

See the [examples guide](examples/README.md). CI sends every file to the bundled language server and asserts its `# EXPECT:` diagnostics exactly.

## Features

- Static `traefik.yml`, `traefik.yaml` and `traefik.toml`, and dynamic file-provider YAML and TOML: HTTP, TCP and
  UDP routers, services, middlewares and TLS.
- Case-insensitive Docker, Compose and Swarm `traefik.*` labels, in list and map syntax.
- Traefik Kubernetes CRDs, with completion, hover and validation of `Middleware` and `MiddlewareTCP` fields from
  the official CRD schemas.
- Kubernetes Gateway API v1/v1beta1 completion, official-CRD hover and workspace validation for Gateways,
  listeners, HTTP/gRPC/TLS routes, Services, ReferenceGrants, filters and TLS certificates.
- Every Traefik 3.8 HTTP and TCP middleware option, generated from the official middleware reference pages.
- Unknown and wrong-version keys (including middleware typos such as `basicAuth.userz`), router rule syntax with v2/v3 matcher differences, routers without rule or
  service, duplicate routers, and undefined services, middlewares, entryPoints and certificate resolvers.
- Conservative dashboard/API, authentication, redirect and TLS lint.
- File-certificate expiry/key-pair insights and optional CertView CodeLens
  ([CertView X.509](https://plugins.jetbrains.com/plugin/30727-x-509-certificate-viewer)).

![Diagnostics, TLS and security lint](https://raw.githubusercontent.com/JuanTorchia/gmm-traefik-jetbrains/main/screenshots/01-diagnostics.png)

![Docker label completion](https://raw.githubusercontent.com/JuanTorchia/gmm-traefik-jetbrains/main/screenshots/02-label-completion.png)

![Certificate details](https://raw.githubusercontent.com/JuanTorchia/gmm-traefik-jetbrains/main/screenshots/03-certificate-hover.png)

![Settings](https://raw.githubusercontent.com/JuanTorchia/gmm-traefik-jetbrains/main/screenshots/04-settings.png)

`demo/` reproduces these screenshots in `./gradlew runIde`.

Ordinary YAML is never claimed. The language server starts only for Traefik-named files, Compose files containing
`traefik.*`, recognizable file-provider configuration, Traefik CRDs and Gateway API resources.

## Settings

Open **Settings → Languages & Frameworks → Traefik Config**.

| Setting | Default | Scope | Description |
| --- | --- | --- | --- |
| Traefik version | `3.8` | Project | Select the 2.11 or 3.8 reference catalog; stored in `.idea/gmm-traefik.xml`. |
| Node.js executable | `node` from PATH | Application | Select the Node.js 22+ executable used for the bundled server. |
| Validate Traefik configuration | Enabled | Application | Enable syntax, catalog and reference diagnostics. |
| Check TLS settings | Enabled | Application | Report obsolete protocols, weak ciphers and insecure verification. |
| Report conservative security findings | Enabled | Application | Report exposed dashboard/API and missing HTTP→HTTPS protection. |
| Inspect file certificates and keys | Enabled | Application | Enable expiry and key-pair diagnostics for project certificates. |
| Warn days before expiry | `30` | Application | Choose the certificate expiry warning window. |
| Complete Traefik keys and label segments | Enabled | Application | Enable schema-aware completion. |
| Show Open in CertView | Enabled | Application | Add a CodeLens when the optional CertView X.509 plugin is installed. |

## FAQ and troubleshooting

### Why is an ordinary YAML file ignored?

The plugin intentionally activates only for recognizable Traefik files, labels, CRDs and Gateway API resources so it does not compete with the IDE YAML support.

### The language server does not start

Run `node --version` and confirm Node.js 22+, or select its executable in settings. Then use **Tools → Traefik Config → Restart Traefik Language Server**. A project-specific warning reports an invalid executable without exposing configuration contents.

### Why does a reference look unresolved?

Open the project containing all related static, dynamic and deployment files. Provider-qualified built-ins are understood; resources that exist only in a remote provider cannot be indexed locally.

### Why is certificate metadata missing?

Certificate paths must resolve inside the project. Confirm the PEM exists, enable certificate inspection, and install [CertView X.509](https://plugins.jetbrains.com/plugin/30727-x-509-certificate-viewer) for the CodeLens hand-off.

### Which IDE builds are supported?

Build 261.26222+ is the compatibility contract. Plugin Verifier checks the minimum IntelliJ platform plus current IntelliJ IDEA and PyCharm builds on every change and release.

The plugin does not execute Traefik, Docker or kubectl. Certificate inspection is restricted to project files by the server.

## Development

```sh
./gradlew test
./gradlew buildPlugin
./gradlew verifyPlugin
./gradlew runIde
```

The plugin ZIP is written under `build/distributions`.

See [CONTRIBUTING](CONTRIBUTING.md), the [Code of Conduct](CODE_OF_CONDUCT.md), [Security Policy](SECURITY.md), [Support guide](SUPPORT.md), and [changelog](CHANGELOG.md). Questions belong in [GitHub Discussions](https://github.com/JuanTorchia/gmm-traefik-jetbrains/discussions).

### Bundled language server

`src/main/language-server/server.js` is built from `gmm-traefik-vscode` at the commit and SHA-256 pinned in
`gradle.properties`. Every build verifies the hash. To update it, build the VS Code server, copy the generated
bundle, update all three pins, and run tests plus Plugin Verifier.

## Release

Publishing a GitHub release `vX.Y.Z` runs `jetbrains-marketplace-release.yml`, which builds, verifies, signs and
publishes the plugin from the `jetbrains-marketplace` environment and attaches the ZIP to the release.

## Support

If this plugin saves you time, you can [sponsor the work on GitHub](https://github.com/sponsors/JuanTorchia) or
[buy me a coffee](https://cafecito.app/juanchiar).

## License

[MIT](LICENSE)
