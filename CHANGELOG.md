# Changelog

## [0.2.1] - 2026-12-09

- Bundle Traefik Config language server 0.2.2.
- Accept valid multi-document Kubernetes resources and Go-templated file-provider configurations.
- Use the compatible non-blocking editor API across the supported IDE range.

## [0.2.0] - 2026-12-07

- Add Kubernetes Gateway API v1/v1beta1 detection for `GatewayClass`, `Gateway`, `HTTPRoute`, `GRPCRoute`,
  `TLSRoute`, `ReferenceGrant` and `BackendTLSPolicy` resources.
- Add schema-aware completion and hover from the official Gateway API v1.7.0 CRDs.
- Add workspace diagnostics for Gateway/listener, hostname, Service/port, `ReferenceGrant`, filter, TLS certificate
  and duplicate-match problems.
- Bundle the security-hardened Traefik Config language server 0.2.1.

## [0.1.0] - 2026-12-05

- Add Traefik 2.11 and 3.8 static, file-provider and Docker/Compose/Swarm label intelligence.
- Add completion, reference hover, diagnostics and router/service/middleware outline.
- Add rule syntax, reference, TLS and conservative security checks.
- Add certificate insights and CertView integration for file-provider certificates.
- Add focused Kubernetes CRD support without taking over unrelated YAML.
