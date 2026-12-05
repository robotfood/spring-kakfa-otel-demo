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
That lets one CVE have different answers: `CVE-2026-41731` (spring-kafka) is `not_affected`
in the producer and `under_investigation` in the consumer.

Products are identified by Maven purl **including the version**, so upgrading a library
drops the old claim and forces a fresh look. If you publish these files for other people,
make the image the product (`pkg:oci/...`) and the library a `subcomponent`.

## First run (2026-12-05)

Before VEX there were 59 distinct High or Critical findings (CVE and package version) across the
four service images and the OTel agent jar. The gate **fails**, as it should: most are not triaged.

| CVE | Component | Target | Status | Reason |
|---|---|---|---|---|
| CVE-2026-43512, CVE-2026-65905 | tomcat-embed-core | all 4 services | `not_affected` | DIGEST authentication is not configured |
| CVE-2026-40477 | thymeleaf | frontend | `not_affected` | No user input reaches the template engine |
| CVE-2026-41731 | spring-kafka | producer | `not_affected` | No consumer, so no inbound headers |
| CVE-2026-41731 | spring-kafka | consumer | `under_investigation` | Must prove the header mapper never runs |
| CVE-2026-33701 | OTel Java agent 2.5.0 | agent | `under_investigation` | Must check for reachable RMI/JMX sockets |

These are first-pass judgments from reading advisories, source and SBOMs. Nothing was tested by
running an exploit, and a second person should review them.

## Next triage

- **Close the two open investigations** within 14 days. For the agent, upgrading to 2.26.1 or later is
  probably cheaper than proving it safe. Both copies are old: the committed jar is 2.5.0 and
  `Dockerfile.base` downloads 2.20.0.
- **Upgrade in bulk.** Tomcat, Jackson, Thymeleaf, Kafka client and PostgreSQL driver findings list
  fixed versions. Spring Boot 3.5.x open source support ended on 2026-06-30, and some Spring fixes
  list only 7.x, so plan a Spring Boot 4 upgrade.
- **Other Thymeleaf CVEs** (CVE-2026-40478, CVE-2026-41901) need their own advisory check.

## Limits

- The pipeline scans the **Paketo images**, as built by CI. `docker-compose` builds from the module
  `Dockerfile`s instead, so those images are not covered. They expect `*-1.0.0.jar` while the POM
  version is `0.0.1`, so they may not build as is.
- Third-party images (Kafka, CockroachDB, Grafana and others) and the `scaler` module are not scanned.
- The Paketo builder is `latest`, so results can change without a commit.
- Actuator exposes `"*"`, which widens what an attacker can reach. Weigh that in every triage.
- The build uses the 3.5.8 `build-image` goal because 3.5.5 cannot talk to Docker Engine 29.
  Application dependencies stay at 3.5.5.

## Signing (step 8)

`attest-local` pushes to a temporary registry on `localhost`, signs with a throwaway key without a
password (in `build/security/keys/`), attaches the SBOM and VEX, and verifies both. Nothing is published.

For real releases, run `cosign attest` in CI against the pushed image digest, ideally keyless with
GitHub OIDC. That writes to Docker Hub and to Sigstore's public transparency log, so it is not wired up yet.

## Twistlock

Prisma Cloud (`twistcli`) is commercial and not used here. To add it later, feed its JSON results
into the same gate, or translate `vex/` into its exception rules.
