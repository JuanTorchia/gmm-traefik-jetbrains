## Summary

Describe the user-visible Traefik or IDE behavior changed.

## Validation

- [ ] `./gradlew test buildPlugin verifyPlugin --no-daemon`
- [ ] `node scripts/check-examples.mjs`
- [ ] The plugin remains compatible with build 261.26222 and later.

## Documentation and compatibility

- [ ] User-visible behavior, examples, screenshots, settings, and CHANGELOG are updated where needed.

## Safety

- [ ] Ordinary non-Traefik YAML remains untouched.
- [ ] No credentials, usable private keys, production certificates, or production configuration are included.
- [ ] Diagnostics are version-aware and actionable.
- [ ] The bundled language-server commit, version, and SHA-256 remain synchronized.
