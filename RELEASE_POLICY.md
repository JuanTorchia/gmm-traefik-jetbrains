# Release policy

This policy describes how changes reach the stable JetBrains Marketplace listing. It documents the evidence that
must be reviewed for a candidate. A merge, successful workflow or changelog entry is not a release.

## Cadence

- Completed changes accumulate on `main` and in [Next release](CHANGELOG.md#next-release).
- Stable releases are limited to at most one per week, scheduled for Monday.
- A skipped Monday does not move the regular stable release to another day or create an extra slot.
- Only remediation for a disclosed CVE or a critical crash fix may bypass the Monday schedule. The GitHub Release
  notes must identify the exception and the evidence reviewed.

The project does not have a JetBrains Marketplace EAP channel configured. If one is added, its availability,
opt-in instructions and promotion rules will be documented before it is used.

## Candidate evidence

Before publishing, select an exact commit already merged to `main` and review its results in
[GitHub Actions](https://github.com/JuanTorchia/gmm-traefik-jetbrains/actions). Review all of the following:

1. The [Build workflow](.github/workflows/build.yml) is green for the candidate commit. It runs the Gradle build,
   [unit and platform tests](src/test), plugin assembly, [documented example checks](scripts/check-examples.mjs),
   resolved-dependency inventory, scanner contract tests and the OSV query.
2. [Plugin Verifier](.github/workflows/build.yml) is green for the IDE matrix defined in
   [build.gradle.kts](build.gradle.kts).
3. The dependency security steps in the [Build workflow](.github/workflows/build.yml) are green. Review the
   retained inventory and plugin ZIP with the coverage limits in the
   [dependency-health record](docs/security/resolved-dependencies.md).
4. [CodeQL](.github/workflows/codeql.yml) is green for the candidate commit.
5. [Bundled server drift](.github/workflows/server-pin-check.yml) is green and current when the candidate is
   selected. It compares the version in [gradle.properties](gradle.properties) with the current Open VSX release.
   The Gradle build separately verifies the bundled file against its pinned SHA-256.
6. [Next release](CHANGELOG.md#next-release) accurately describes the candidate. Published history remains visible
   in [GitHub Releases](https://github.com/JuanTorchia/gmm-traefik-jetbrains/releases).

If a required result is missing, stale, cancelled or red, do not publish. Rerun the relevant workflow or choose a
new candidate and review its evidence. A passing check is evidence for the commit it tested, not for later changes.

## Reproduce the checks

Use JDK 21 and Node.js 22 or newer, as configured by the workflows. From the repository root, run:

```bash
./gradlew build buildPlugin verifyPlugin --no-daemon
node scripts/check-examples.mjs
./gradlew --init-script scripts/security/inventory.init.gradle securityInventory --no-daemon
python3 scripts/security/inventory_package.py
python3 -m unittest discover -s scripts/security -p 'test_*.py'
python3 scripts/security/scan_osv.py
```

Plugin Verifier downloads several IDEs and can require substantial disk space. To reuse local IDE installations,
use the supported `verifierLocalIdes` property documented in [README development](README.md#development).

Reproduce the Bundled server drift comparison with the same inputs used by its workflow:

```bash
pinned=$(sed -nE 's/^traefikServerVersion=//p' gradle.properties)
latest=$(curl -fsSL --retry 3 'https://open-vsx.org/api/gmm/gmm-traefik-vscode' | jq -r .version)
printf 'Bundled gmm-traefik-vscode %s, latest %s\n' "$pinned" "$latest"
test "$(printf '%s\n%s\n' "$pinned" "$latest" | sort -V | tail -1)" = "$pinned"
```

Local commands support investigation, but the linked GitHub Actions results are the evidence for the exact
candidate commit. Contributors follow [CONTRIBUTING](CONTRIBUTING.md), and vulnerabilities must be reported through
the private process in [SECURITY](SECURITY.md).

## Publication boundary

After reviewing the evidence, update the plugin change notes and create the intended GitHub Release with its
version tag. The [JetBrains Marketplace Release workflow](.github/workflows/jetbrains-marketplace-release.yml)
checks out that tag, builds and verifies it again, publishes it, and attaches the resulting ZIP to the release.

Do not change `pluginVersion` merely to prepare a candidate. A policy or documentation change does not create a
tag, GitHub Release or Marketplace publication.
