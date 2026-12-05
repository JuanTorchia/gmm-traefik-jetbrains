# Traefik Config (GMM) for JetBrains IDEs

Traefik Proxy configuration intelligence for JetBrains IDEs, powered by the same bundled language server as the private [VS Code/Open VSX extension](https://github.com/JuanTorchia/gmm-traefik-vscode).

## Features

- Static `traefik.yml`, `traefik.yaml` and `traefik.toml` configuration.
- Dynamic file-provider HTTP, TCP and UDP routers, services, middlewares and TLS.
- Case-insensitive Docker, Compose and Swarm `traefik.*` labels.
- Focused Traefik Kubernetes CRD support.
- Traefik 2.11 and 3.8 completion, official-reference hover, diagnostics and outline.
- Router relationship checks and v2/v3 rule syntax validation.
- Conservative dashboard/API, authentication, redirect and TLS lint.
- File-certificate expiry/key-pair insights and optional CertView CodeLens.

Ordinary YAML is never claimed. The language server starts only for Traefik-named files, Compose files containing `traefik.*`, recognizable file-provider configuration and Traefik CRDs.

## Requirements

- A JetBrains IDE based on 2026.1.4 or newer.
- Node.js 24 or newer from PATH, or selected in **Settings → Languages & Frameworks → Traefik Config**.

The plugin does not execute Traefik, Docker or kubectl. Certificate inspection is restricted to project files by the server.

## Development

```sh
./gradlew test
./gradlew buildPlugin
./gradlew verifyPlugin
```

The plugin ZIP is written under `build/distributions`.

### Bundled language server

`src/main/language-server/server.js` is built from `gmm-traefik-vscode` at the commit and SHA-256 pinned in `gradle.properties`. Every build verifies the hash. To update it, build the VS Code server, copy the generated bundle, update all three pins, and run tests plus Plugin Verifier.

## Release status

This repository and plugin are private. There is no publication workflow; publishing requires Juan's separate approval.

## License

[MIT](LICENSE)
