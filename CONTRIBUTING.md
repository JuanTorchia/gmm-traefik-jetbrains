# Contributing

Thank you for improving Traefik Config (GMM). Use [GitHub Discussions](https://github.com/JuanTorchia/gmm-traefik-jetbrains/discussions) for support and design questions, and an issue for reproducible defects.

## Development

1. Install Java 21 and Node.js 22 or newer.
2. Run `./gradlew test buildPlugin verifyPlugin --no-daemon` and `node scripts/check-examples.mjs` before opening a pull request.
3. Add or update a realistic example or fixture for behavior changes.
4. Keep the bundled language server pins in `gradle.properties` synchronized with their source artifact.

Pull requests should be focused, explain the user-visible effect, and include tests. By participating, you agree to the [Code of Conduct](CODE_OF_CONDUCT.md).

Merging does not publish the plugin. Maintainers follow [RELEASE_POLICY.md](RELEASE_POLICY.md) when selecting and
validating a release candidate.
