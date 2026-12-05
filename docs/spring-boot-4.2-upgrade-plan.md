# Plan: upgrade to Spring Boot 4.2 with the Moderne recipe

Status: draft, written 2026-12-05. Nothing has been run or upgraded yet.

Recipe: [`io.moderne.java.spring.boot4.UpgradeSpringBoot_4_2`](https://codegenomeproject.org/recipes/io.moderne.java.spring.boot4.UpgradeSpringBoot_4_2)

## Goal

Move from Spring Boot 3.5.5 (Framework 6.2.10) to Spring Boot 4.2.x (Framework 7.1), with the recipe making the changes and us verifying them.

## How the recipe is built

Each release recipe starts by running the one before it, so a single 4.2 run covers the whole path:

`3.5` → `4.0` → `4.1` → `4.2`

We run them one at a time anyway, so a failure points at one stage.

| Stage | Recipe ID | Parts relevant to this repo |
|---|---|---|
| A | `io.moderne.java.spring.boot3.UpgradeSpringBoot_3_5` | Parent and plugin to 3.5.x, property and deprecation changes |
| B | `io.moderne.java.spring.boot4.UpgradeSpringBoot_4_0` | Framework 7.0, Spring Kafka 4.0, Kafka 4.1, modular starters, `spring-boot-starter-web` rename, Jackson 3, JUnit/Mockito and property changes |
| C | `io.moderne.java.spring.boot4.UpgradeSpringBoot_4_1` | Spring Kafka 4.1, Kafka 4.2, Hibernate 7.4, more starter relocations, `RestTemplate` to `RestClient` |
| D | `io.moderne.java.spring.boot4.UpgradeSpringBoot_4_2` | Framework 7.1, Kafka 4.4, `KafkaProperties` build methods, 4.2 properties, forwarded-header and Tomcat redirect behaviour |

## Conditions of using the tool

- The recipes are labelled **Proprietary**. They run through the Moderne CLI (`mod`).
- Resolving them needs a repository token from <https://codegenomeproject.org/token> (GitHub or Google sign-in).
- No price is stated on the recipe, token, terms or privacy pages. The terms grant use "for your own internal use". Check what the token page and CLI licence say at sign-in.
- The privacy policy covers the website only. What `mod` sends off the machine is not described there; read the CLI docs before the first run.
- This GitHub repository is public.

## Phase 0: protect and prepare

1. Commit the pending POM changes (`image.publish`). Decide separately about the untracked `.cgcignore`, `CLAUDE.md` and `security/` (check `security/tools.env` for secrets first).
2. Work on a branch, `upgrade/spring-boot-4.2`.
3. **Do not open a PR or push to `main` yet.** `.github/workflows/ci.yml` runs `spring-boot:build-image` on both, and publishing is on by default, so it would overwrite the Docker Hub tags with upgraded images. Change CI so PRs pass `-Dimage.publish=false`.
4. Tooling: this Mac has JDK 17 only and no `mvn` on the PATH. Install JDK 21 and Maven.

## Phase 1: baseline on 3.5.5

1. `mvn clean verify -Dimage.publish=false`; record every test result. The `@SpringBootTest` classes may need a reachable database, so note what already fails.
2. Build images locally (`mvn spring-boot:build-image -DskipTests -Dimage.publish=false`) and run the Compose stack.
3. Publish a message; confirm it reaches CockroachDB and the WebSocket UI, and shows as one trace in Tempo.
4. Save `mvn dependency:tree`, a Prometheus metric name list and the actuator endpoint list for comparison.

### Baseline results, 2026-12-05 (partial)

Run with Maven in Docker (`maven:3.9-eclipse-temurin-21`) on a copy of the working tree.

- As is: `mvn clean verify` **fails** in the producer: `junit-jupiter` cannot discover tests. Consumer and both websocket modules pass (1 test each).
- With the `<version>` pins removed from `junit-jupiter-engine`, `mockito-core` and `mockito-junit-jupiter` in the producer POM (tried on the copy only): build succeeds, 4 of 4 tests pass.
- Trivy on a Maven-generated aggregate SBOM (`org.cyclonedx:cyclonedx-maven-plugin:2.9.1:makeAggregateBom`, then `trivy sbom`): 15 critical, 38 high, 37 medium, 11 low. Criticals shown are in `tomcat-embed-core` 10.1.44, `spring-webmvc` 6.2.10 and Thymeleaf 3.1.3. This covers Maven dependencies only, not the image's OS, JRE or the OpenTelemetry agent; `security/vex.sh` scans the images.
- Not yet done: image build, Compose end-to-end check, trace, metric and endpoint snapshots.

### Trivy through Maven (proposed, not written)

A `security` profile in the root POM that generates the SBOM with the CycloneDX plugin and runs Trivy from the pinned image in `security/tools.env`. It needs Maven on the host (a Maven container has no Docker CLI). Reuse `security/gate.py` for pass/fail rather than adding a second gate.

## Phase 2: set up the CLI

1. Install `mod`. Download and read the install script rather than piping `https://app.moderne.io/cli` to `bash`.
2. Create the token yourself and add it (keep it out of the repo and shell history):
   `mod config recipes artifacts maven add https://artifacts.codegenomeproject.org/maven --user=<email> --password=<token>`
3. Install the recipes (the recipe page: "Install it once from Recipe actions"). Confirm exact command syntax with `mod --help`.
4. `mod build .` and check that all four modules parsed. `scaler/` is not in the root reactor and has no Spring parent; it is out of scope.

## Phase 3: run the stages

For each of A, B, C, D:

1. `mod run . --recipe=<ID>`
2. Review the generated patch before applying it.
3. Apply, then check that nothing under `scaler/` or `kafka-otel-websocket-frontend/` changed unexpectedly.
4. `mvn clean verify -Dimage.publish=false`
5. Fix what breaks, then commit: recipe output and hand fixes in separate commits.

Stop at a stage if it does not build. Do not stack the next recipe on a broken tree.

## Phase 4: things to check by hand

These come from reading the repo. We do not yet know which the recipe handles.

| Item | Where | Concern |
|---|---|---|
| Pinned test libraries: JUnit 5.7.0, Mockito 3.6.28 | producer POM | Likely to clash with the versions Boot 4 manages; remove the pins |
| Old `ConsumerRecord` constructor with checksum | `KafkaMessageConsummerToDbTest` | Expected not to compile on Kafka 4.x clients |
| Plain `spring-kafka` dependency | producer and consumer POMs | Boot 4 splits auto-configuration into modules; confirm the Kafka starter replaces it |
| Plain `spring-websocket` / `spring-messaging` | websocket modules | Confirm the right starter and auto-configuration |
| Direct Jackson 2 dependencies | websocket POM | No Java file imports Jackson; probably removable |
| `javax.annotation-api` 1.3.2, EclipseLink 3.0.3, H2 | consumer and websocket POMs | Appear unused; remove if build and runtime agree |
| `hibernate-core`, `hibernate-jpamodelgen` | consumer and websocket POMs | The model generator artifact is renamed in Hibernate 7 |
| Lombok 1.18.40, compiler plugin 3.14.0 | root POM | Confirm they work with the new parent |
| `management.*` properties | all `application.yml` | Confirm renamed keys; some existing ones may already be ignored |
| `ddl-auto` set to a literal placeholder | consumer and websocket `application.yml` | Existing oddity; check how tables get created during the baseline |
| OpenTelemetry Java agent 2.18.0 | `docker-compose/base-image`, images | Check support for Boot 4.2 and Kafka 4.4; the recipe does not cover it |
| `cp-kafka:7.0.1` broker | `docker-compose.yaml`, Helm | Old broker against 4.4 clients; test, and consider upgrading |
| CI and docs | `ci.yml`, `CLAUDE.md` | Update versions by hand |

## Phase 5: verify and ship

1. Repeat Phase 1 on 4.2 and compare tests, dependency tree, metric names (Grafana dashboards), actuator endpoints and traces.
2. Run both Locust targets briefly and compare latency with the baseline.
3. Deploy the Helm chart to a test namespace if a cluster is available.
4. Merge only after CI no longer publishes from PRs.

Rollback: delete the branch. Published images are untouched as long as Phase 0 step 3 is followed.

## Done when

- The build and tests pass on 4.2.x with no new skipped tests.
- A message goes end to end with a complete trace.
- Dashboards still have data.
- The 4.2 recipe, run again, proposes no further changes.

## Open decisions

1. Are the Proprietary recipe terms acceptable? If not, the fallback is the OpenRewrite community recipes plus the official migration guides, which needs a separate plan.
2. Upgrade the Kafka broker and OpenTelemetry agent in the same branch, or afterwards? Recommended: only if verification requires it.
3. Turn this into the `spring-boot-upgrade` skill after one successful run, using what actually broke.
