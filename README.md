# Traefik Config (GMM) for JetBrains IDEs

[![JetBrains Marketplace](https://img.shields.io/jetbrains/plugin/v/37070?label=JetBrains%20Marketplace&logo=jetbrains)](https://plugins.jetbrains.com/plugin/37070-traefik-config-gmm-)
[![Downloads](https://img.shields.io/jetbrains/plugin/d/37070?label=Downloads)](https://plugins.jetbrains.com/plugin/37070-traefik-config-gmm-)
[![Build](https://github.com/JuanTorchia/gmm-traefik-jetbrains/actions/workflows/build.yml/badge.svg)](https://github.com/JuanTorchia/gmm-traefik-jetbrains/actions/workflows/build.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)

**Traefik Proxy configuration support with a real language server, free.** Completion, official-reference hover,
diagnostics and structure for Traefik 2.11 and 3.8 static configuration, file-provider routing,
Docker/Compose/Swarm labels and Traefik Kubernetes CRDs.

The plugin bundles the same 0.2.0 language server as the
[Traefik Config (GMM) VS Code extension](https://github.com/JuanTorchia/gmm-traefik-vscode).

Built and maintained by [Juan Torchia](https://github.com/JuanTorchia) as part of
[GMM Software Solutions](https://gmmhub.net/). Product page:
[gmmhub.net/products/traefik-jetbrains](https://gmmhub.net/products/traefik-jetbrains).

## Features

- Static `traefik.yml`, `traefik.yaml` and `traefik.toml`, and dynamic file-provider YAML and TOML: HTTP, TCP and
  UDP routers, services, middlewares and TLS.
- Case-insensitive Docker, Compose and Swarm `traefik.*` labels, in list and map syntax.
- Focused Traefik Kubernetes CRD support.
- Kubernetes Gateway API v1/v1beta1 completion, official-CRD hover and workspace validation for Gateways,
  listeners, HTTP/gRPC/TLS routes, Services, ReferenceGrants, filters and TLS certificates.
- Unknown and wrong-version keys, router rule syntax with v2/v3 matcher differences, routers without rule or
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

## Install

From the [JetBrains Marketplace](https://plugins.jetbrains.com/plugin/37070-traefik-config-gmm-): **Settings → Plugins →
Marketplace**, search for **Traefik Config (GMM)**.

## Requirements

- A JetBrains IDE based on 2026.1.4 or newer.
- Node.js 24 or newer from PATH, or selected in **Settings → Languages & Frameworks → Traefik Config**.

The plugin does not execute Traefik, Docker or kubectl. Certificate inspection is restricted to project files by the
server.

## Development

```sh
./gradlew test
./gradlew buildPlugin
./gradlew verifyPlugin
./gradlew runIde
```

The plugin ZIP is written under `build/distributions`.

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
