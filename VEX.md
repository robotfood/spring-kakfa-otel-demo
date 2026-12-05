# VEX notes

VEX (Vulnerability Exploitability eXchange) answers the question a scanner cannot:
**"this component has CVE-X, but does it affect this product?"**

- A **VEX statement** is one claim: vulnerability + product + status.
- A **VEX document** is a file of statements. Here they are [OpenVEX](https://github.com/openvex/spec) JSON in `vex/`.
- A **VEX policy** is your rules about those claims: who writes them, what evidence they need, when they expire and what fails the build.

## Pipeline

```mermaid
flowchart TD
    A["1. Build service images<br/>(Maven + Paketo, no push)"] --> B["2. SBOM per image<br/>(Trivy, CycloneDX)"]
    B --> C["3. Scan SBOM for CVEs<br/>(Trivy)"]
    C --> D{"High or Critical<br/>without a VEX answer?"}
    D -- yes --> E["4. Triage<br/>loaded? reachable?<br/>attacker-controllable?"]
    E -- "can be fixed" --> P["Upgrade or remove<br/>the component"]
    P --> A
    E -- "needs a decision recorded" --> F["5. Write VEX in vex/<br/>reviewed by pull request"]
    F --> G["6. Re-scan with VEX applied"]
    G --> D
    D -- no --> H{"7. Policy gate<br/>valid, not expired,<br/>nothing 'affected'?"}
    H -- fail --> E
    H -- pass --> I["8. Sign and attach SBOM + VEX<br/>(cosign attest)"]
    I --> J["9. Daily re-check"]
    J --> C
```

## Statuses

| Status | Meaning | Required here | Gate |
|---|---|---|---|
| (none) | Nobody has looked | | fails |
| `under_investigation` | Being triaged | `status_notes` recommended | passes for 14 days |
| `affected` | Exploitable | `action_statement` | fails |
| `not_affected` | Present, not exploitable | justification **and** `impact_statement` | passes, re-review after 180 days |
| `fixed` | Remediated | | passes |

Justifications for `not_affected`:

| Justification | Use when |
|---|---|
| `component_not_present` | The scanner is wrong: the component is not in the product |
| `vulnerable_code_not_present` | The component is there, the flawed code is not |
| `vulnerable_code_not_in_execute_path` | The flawed code never runs |
| `vulnerable_code_cannot_be_controlled_by_adversary` | It runs, but an attacker cannot influence it |
| `inline_mitigations_already_exist` | A built-in protection blocks exploitation |

The OpenVEX spec accepts a justification *or* an impact statement. Requiring both is this project's policy.

## Policy

The numbers and rules live at the top of `security/gate.py`.

1. Every High or Critical finding needs a fix or a VEX statement.
2. `not_affected` needs evidence someone else can check, and says when to re-check.
3. If you cannot prove it, use `under_investigation`.
4. Prefer upgrading or removing a component over arguing it is safe.
5. VEX changes are reviewed by pull request, ideally by someone other than the author.
   Enforcing that needs branch protection and CODEOWNERS, which are not set up.

## Commands

Needs Docker and `python3`. All tools are open source, run in containers and are pinned by digest in `security/tools.env`.

```bash
security/vex.sh all                                   # build, SBOM, scan, gate
security/vex.sh sbom spring-kafka-otel-consumer       # one target at a time
security/vex.sh scan spring-kafka-otel-consumer
security/vex.sh gate spring-kafka-otel-consumer
security/vex.sh attest-local spring-kafka-otel-consumer
mvn verify -Psecurity -fae                            # dependency-only scan and gate, per module
cd security && python3 -m unittest test_gate          # test the policy
```

Reports are written to `build/security/` (gitignored).

| Job | Tool |
|---|---|
| Build | Maven, Paketo buildpacks |
| SBOM and scan | Trivy (applies OpenVEX with `--vex`) |
| Authoring VEX | Text editor or [vexctl](https://github.com/openvex/vexctl) |
| Policy gate | `security/gate.py` |
| Sign and attach | cosign |

Trivy releases and images were compromised in March 2026
([GHSA-69fq-xp46-6x23](https://github.com/aquasecurity/trivy/security/advisories/GHSA-69fq-xp46-6x23)),
so update pins deliberately and verify the signature:

```bash
source security/tools.env
docker run --rm $COSIGN_IMAGE verify $TRIVY_IMAGE \
  --certificate-identity-regexp '^https://github.com/aquasecurity/' \
  --certificate-oidc-issuer https://token.actions.githubusercontent.com
```

## How statements are scoped

Each target has its own file, `vex/<target>.openvex.json`, applied only to that target's scan.
That lets one CVE have different answers in different services.

Products are identified by Maven purl **including the version**, so upgrading a library
drops the old claim and forces a fresh look. If you publish these files for other people,
make the image the product (`pkg:oci/...`) and the library a `subcomponent`.

## History (2026-12-05)

| Stage | Distinct High or Critical findings | Gate |
|---|---|---|
| First run, Spring Boot 3.5.5 | 59 | fails |
| After the Spring Boot 4.2.0 and OTel agent 2.34.0 upgrades | 3 | fails |
| After overriding snappy-java to 1.1.10.9 and lz4-java to 1.11.4 | 0 | passes |

There are **no VEX statements at the moment**: every finding was fixed, so `vex/` is empty.
The first round of statements covered old versions and is in git history (commit `783c546c`),
which is a useful set of examples.

The same CVE can need different answers per service. For CVE-2026-108106 (snappy decompression),
the draft triage was `affected` for the consumer, which decompresses whatever is published to its
topic, and `not_affected` for the producer, which only compresses with gzip. Both were patched instead.

## Adding a statement

When a finding cannot be fixed yet, create `vex/<target>.openvex.json`:

```json
{
  "@context": "https://openvex.dev/ns/v0.2.0",
  "@id": "https://openvex.dev/docs/spring-kafka-otel-demo/<target>",
  "author": "<who decided>",
  "timestamp": "<now, RFC 3339>",
  "version": 1,
  "statements": [{
    "vulnerability": { "name": "<CVE>" },
    "products": [{ "@id": "<package purl with version, from the gate output or SBOM>" }],
    "status": "under_investigation",
    "status_notes": "<what is known and what still has to be checked>"
  }]
}
```

Delete statements once their component is upgraded. The gate checks the age of every statement,
including ones that no longer match anything.

## Limits

- The pipeline scans the **Paketo images**, as built by CI. `docker-compose` builds from the module
  `Dockerfile`s instead, so those images are not covered.
- Third-party images (Kafka, CockroachDB, Grafana and others) and the `scaler` module are not scanned.
- The Paketo builder is `latest`, so results can change without a commit.
- Actuator exposes `"*"`, which widens what an attacker can reach. Weigh that in every triage.

## Signing (step 8)

`attest-local` pushes to a temporary registry on `localhost`, signs with a throwaway key without a
password (in `build/security/keys/`), attaches the SBOM and VEX, and verifies both. Nothing is published.

For real releases, run `cosign attest` in CI against the pushed image digest, ideally keyless with
GitHub OIDC. That writes to Docker Hub and to Sigstore's public transparency log, so it is not wired up yet.

## Twistlock

Prisma Cloud (`twistcli`) is commercial and not used here. To add it later, feed its JSON results
into the same gate, or translate `vex/` into its exception rules.
