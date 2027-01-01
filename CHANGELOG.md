# Changelog

## Next release

- Bundle Traefik Config language server 0.5.0 plus its unreleased changes below.
- Validate router rules with the grammar Traefik uses, in labels, YAML and TOML. `Host('a.com')`, `Host(a.com)`, matchers without an operator, a single `&` and v1 `Host:a.com` now get an error, and ``Host(`a.com`, `b.com`)`` gets a warning in v3. A quick fix replaces single quotes with backticks. Rules are accepted as v2 when `ruleSyntax`, `core.defaultRuleSyntax` or a Traefik 2 image in the Compose file selects it.
- Apply the security and TLS lint to the flags in the `command` of a Compose service that runs Traefik (`--api.insecure=true`, `insecureSkipVerify`, an HTTP entryPoint without an HTTPS redirect), and check the `entrypoints` and `tls.certresolver` of routers against the names those flags define.
- Warn about a `basicAuth` password hash in Compose labels whose `$` is not doubled, with a quick fix. Compose replaces parts of the hash with empty variables and Traefik answers 401. Variables such as `${USERS}` are accepted.
- Validate the `match` of each route in `IngressRoute` and `IngressRouteTCP` with the same rule checks and quick fix. Kubernetes accepts a rule such as ``Host(`a.com`) && PathPrefx(`/api`)``, but Traefik disables the router and answers 404. The `syntax` of the route selects v2 or v3.
- Warn about unknown fields in `IngressRoute`, `IngressRouteTCP` and `IngressRouteUDP`, from the official CRD schemas. Kubernetes rejects `entrypoints`, `middleware` and `tls.certresolver`; the warning gives the right capital letters when only those differ.
- Report an unknown field in a Traefik CRD once, not again for each field below it, and skip resources of other API groups in the same file.
- Stop reporting the dynamic sections (`http`, `tcp`, `udp` and `tls`) of a static file as unknown when `providers.file.filename` points to that same file, as in the cookiecutter-django template, and give them the checks, completion and hover of dynamic configuration. Without that reference Traefik ignores them and the warning stays.
- Stop reporting flags when the service mounts a static configuration file such as `/etc/traefik/traefik.yml`, because Traefik then ignores them.
- Stop reporting a router as defined more than once when several Compose services define it with the same configuration, as in blue/green deployments: Traefik merges it. The error stays when the router, or the service or middlewares it uses, differ, and when no label names its service, because then Traefik drops the router or disables it.
- Stop reporting custom labels outside `traefik.http`, `tcp`, `udp` and `tls`, such as `traefik.constraint-label`, and `traefik.docker.lbswarm` as unknown. Misspelled labels (`traefik.htpp`, `traefik.enabled`), options in the wrong place (`traefik.routers`, `traefik.network`) and v1 labels (`traefik.frontend.rule`) still get a warning.

## [0.4.0] - 2026-12-28

Bundles Traefik Config language server 0.5.0.

### Added

- Validate the static options given as flags in the `command` of a Compose or Swarm service that runs Traefik, also in files without Traefik labels. Unknown flags such as `--certificatesresolvers.le.acme.tlschalenge`, which stop Traefik from starting, get a warning, and so do flags that the major version of the image does not have, such as `--providers.docker.swarmMode` with `traefik:v3.8`. The image tag selects the catalog.

### Changed

- Gateway API: a listener that terminates TLS with `tls.options` and no `certificateRefs` now gets the warning `gateway-tls-options-only` instead of the error `gateway-tls-certificate-required`. The Gateway API CRD accepts it, but Traefik 3.8 and NGINX Gateway Fabric 2.9 reject the listener at runtime.
- New plugin icon, part of the shared GMM icon set.

### Fixed

- Stop claiming YAML that belongs to other tools. A file is dynamic configuration only when a Traefik section is a direct child of its root key (`http.routers`, `tcp.services`, `tls.options`, `tls.stores`...), so a Home Assistant `configuration.yaml` or a Nuclei template no longer gets unknown-key warnings. Quoted root keys and flow mappings are now recognized.
- Resolve YAML aliases and merge keys. A router with `<<: *base` inherits the fields of its anchor instead of reporting `<<` as an unknown key and a missing service or rule.
- Stop reporting a missing rule on UDP routers, which have none in Traefik, and a missing service on parent routers in Traefik 3 multi-layer routing. Leaf and standalone routers without a service are still reported.
- Gateway API: stop reporting `gateway-hostname-not-covered` when a wildcard hostname matches more than one label, such as a `*.example.com` listener and a route for `foo.test.example.com`.
- Accept `name` and `namespace` in `providers.kubernetesGateway.gateways` in static configuration instead of reporting them as unknown keys.

## [0.3.10] - 2026-12-20

- Bundle Traefik Config language server 0.4.8.
- Mask Helm and Go template actions across lines: multi-line `{{- /* ... */}}` comments, actions split over several lines and braces inside template strings no longer produce false YAML syntax errors in Traefik CRD templates.
- Validate a `traefik.yml` or `traefik.yaml` that is really a Docker Compose or Swarm stack as Compose, checking its `traefik.*` labels instead of reporting every Compose key as an unknown static option.

## [0.3.9] - 2026-12-19

- Bundle Traefik Config language server 0.4.7.
- Accept `traefik.http.services.<name>.loadBalancer.servers[n].weight`, as shown in the Traefik load balancing service reference, instead of reporting it as an unknown label.

## [0.3.8] - 2026-12-18

- Bundle Traefik Config language server 0.4.6.
- Parse TOML configuration with a real TOML parser: arrays of tables (`[[http.services.s.loadBalancer.servers]]`), array values (`middlewares = ["a", "b"]`) and multi-line arrays no longer produce false unknown-key, undefined-reference or syntax diagnostics. The official Traefik v3.8 `file.toml` references validate cleanly, and TOML syntax errors point at their exact position.

## [0.3.7] - 2026-12-17

- Bundle Traefik Config language server 0.4.4.
- Report typos under the `tap`, `encodedCharacters` and `grpcWeb` middlewares as unknown keys instead of attributing them to Traefik 2.11, and warn that these middlewares are not available when targeting Traefik 2.11. Open-ended options now apply only to Traefik Hub middlewares and plugins.

## [0.3.6] - 2026-12-16

- Bundle Traefik Config language server 0.4.3.
- Parse Docker Compose labels containing `${VAR}` interpolation in keys and values, treating interpolated segments as wildcards while preserving unknown-key checks on static segments and truly missing static references.
- Detect and validate Docker Swarm stack files (`docker-stack*.y(a)ml`, `stack*.y(a)ml`, `*.stack.y(a)ml`, `*.docker-stack.y(a)ml`) including `deploy.labels`, without claiming non-Compose YAML.
- Add the Traefik 3.8 HTTP and TCP `serversTransports` catalog with completion, hover and unknown-key detection (including `peerCertSANs`), and warn when deprecated `peerCertURI` is used in Traefik 3.8.
- Detect Kubernetes Gateway API YAML manifests when `apiVersion` or `kind` carries inline YAML comments or quotes, without matching across YAML document boundaries.

## [0.3.5] - 2026-12-14

- Bundle Traefik Config language server 0.4.2.
- Report an error when both `providers.kubernetesGateway.gatewayClass` and `labelSelector` are non-empty in Traefik 3.8 YAML or TOML. Warn about a deprecated selector used alone and explain how to select a GatewayClass by name. Traefik 2.11 validation is unchanged.

## [0.3.4] - 2026-12-13

- Bundle Traefik Config language server 0.4.1, validated against the official Traefik 3.8 `docker-labels.yml` and
  static and dynamic `file.yaml` references:
  - no false "Unknown Traefik label" on `traefik.http.routers.<name>.tls.domains[0].main` and `.sans`;
  - no false "belongs to Traefik 2.11" on `entryPoints.<name>.http.tls.domains[].main`/`sans` and
    `providers.plugin.<name>` settings;
  - accept the Traefik 3.8 labels `loadbalancer.strategy`, `server.preservepath` and
    `passiveHealthCheck.failureWindow`/`maxFailedAttempts`.
- Cover wildcard certificate domains in the static and Compose examples checked in CI.

## [0.3.3] - 2026-12-13

- Add *Help | Traefik Config (GMM): Star on GitHub / Report Issue*, which opens the repository, the issue tracker or
  GitHub Discussions.
- Add an occasional notification that asks for a Marketplace rating or a GitHub star: only after five days of use over
  two weeks, never in the first session, at most twice, with *Later* and *Don't ask again*. No telemetry or network
  calls.
- Point the Marketplace vendor link to the GitHub repository.

## [0.3.2] - 2026-12-13

- Bundle Traefik Config language server 0.3.2: service and middleware references resolve across file-provider
  dynamic configuration files in the project, not only open editors, so a `directory` layout (`routers.yml`,
  `services.yml`, `middlewares.yml`) no longer reports "is not defined in the workspace".
- Run Plugin Verifier against the stable IntelliJ IDEA and PyCharm 2026.3.1 builds.

## [0.3.1] - 2026-12-11

- Bundle Traefik Config language server 0.3.1.
- Fail a weekly CI check when Open VSX has a newer `gmm-traefik-vscode` than the bundled server.

## [0.3.0] - 2026-12-10

- Bundle Traefik Config language server 0.3.0.
- Complete, document and validate every Traefik 3.8 HTTP and TCP middleware option in file-provider YAML/TOML and
  Docker labels, generated from the official middleware reference (for example `basicAuth.userz` is now reported).
- Cover options added in Traefik 3.7 and 3.8, such as `forwardAuth.maxResponseBodySize`, `retry.status`,
  `buffering.disableRequestBuffer` and the `tap` middleware.
- Add completion, hover and validation for `Middleware` and `MiddlewareTCP` CRD fields.

## [0.2.2] - 2026-12-09

- Add realistic, commented examples for static, dynamic, Compose, Traefik CRD, Gateway API and certificate workflows, verified against the bundled language server in CI.
- Add multichannel installation, compatibility, configuration, troubleshooting and feature-to-example guidance.
- Add structured issue forms and community contribution, security, conduct and support documentation.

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
