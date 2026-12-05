# Plan: upgrade to Spring Boot 4.2 with the Moderne recipe

Status: upgraded to 4.2.0 on 2026-12-05. See "Outcome" below. The Moderne phases were not used.

Recipe: [`io.moderne.java.spring.boot4.UpgradeSpringBoot_4_2`](https://codegenomeproject.org/recipes/io.moderne.java.spring.boot4.UpgradeSpringBoot_4_2)

## Outcome

Done with OpenRewrite instead of the Moderne recipe (no token, no proprietary licence): `rewrite-spring` `UpgradeSpringBoot_4_0`, then the parent version raised to 4.1.3 and 4.2.0. Build, 4 tests and `scripts/e2e.sh` passed at each version. The websocket push check was added after the 4.2.0 step and run on 4.2.0 only.

- Hand fixes: Kafka 4 `ConsumerRecord` constructor in a test, unused Hibernate annotation processor removed, OpenTelemetry agent 2.5.0 to 2.34.0 (the old one lost the producer-to-consumer trace), `security/vex.sh` uses the project's build-image plugin.
- Boot's properties migrator reported nothing on 4.2.0. The 4.1 and 4.2 migration guides were not reviewed line by line.
- Compared with 3.5.5: the `caches` actuator endpoints are gone, and some `*_active_*`, Kafka io-wait and GC phase metric names disappeared (see `docs/baseline-4.2.0/`). No metric matched in the Grafana dashboards was lost.
- Security gate: websocket and frontend pass; producer and consumer each have 3 High findings left.
- Not checked: load testing, Helm, CI on GitHub, `management.*` keys that were already stale on 3.5.5.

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
4. Tooling: JDK 21 (`brew install openjdk@21`, set `JAVA_HOME`) and Maven.

## Phase 1: baseline on 3.5.5

1. `mvn clean verify -Dimage.publish=false`; record every test result. The `@SpringBootTest` classes may need a reachable database, so note what already fails.
2. Build images locally (`mvn spring-boot:build-image -DskipTests -Dimage.publish=false`) and run the Compose stack.
3. Publish a message; confirm it reaches CockroachDB and the WebSocket UI, and shows as one trace in Tempo.
4. Save `mvn dependency:tree`, a Prometheus metric name list and the actuator endpoint list for comparison.

### Baseline results, 2026-12-05

Phases 0 and 1 are done on branch `upgrade/spring-boot-4.2`.

- Tests: 4 of 4 pass with JDK 21 (`mvn clean verify -Dimage.publish=false`).
- Compose end to end: published messages reach CockroachDB (every HTTP 200 stored; the producer fails some requests on purpose). A single trace in Tempo spans producer and consumer. Loki receives logs from the services and Kafka. All Prometheus targets are up. The frontend, landing page and Grafana answer HTTP 200.
- Snapshots of metric names, actuator endpoints and dependency trees: `docs/baseline-3.5.5/`.
- Security: `mvn verify -Psecurity -fae` runs and the gate fails on all four services (38 to 44 blocking High or Critical findings each, dependencies only).
- Fixed on the way: pinned test libraries, jar names and a missing base image in the Dockerfiles, a host port clash, unpinned Compose images, database creation, `ddl-auto`, Kafka bootstrap address, Tempo volume permissions and a Prometheus target.
- Not checked: live WebSocket updates in a browser, Locust load and latency, the Helm chart.
- Known: Kafka's agent gets HTTP 404 exporting metrics, because the collector has no metrics pipeline. `spring-boot:build-image` on 3.5.5 cannot talk to Docker Engine 29 (see `security/vex.sh`).

Run Trivy through Maven with `mvn verify -Psecurity -fae`; it needs Maven, JDK 21 and Docker. `security/vex.sh all` scans the full images.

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
