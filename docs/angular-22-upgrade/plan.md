# Angular 19.1.4 → 22 upgrade plan

App: `kafka-otel-websocket-frontend` (not built by CI, Compose or Helm). Versions on 2026-12-05: core 22.3.2, CLI 22.3.0.
All breaking changes and deprecations: [changelog.md](changelog.md). The JavaScript-rendered angular.dev update guide and the release blog posts were not read.

Stages: 19 → 20 → 21 → 22, one `ng update` each. No third-party packages with Angular peers. Local Node 26.8.1 satisfies every stage; Angular 22 needs `^22.22.3 || ^24.15.0 || >=26`.

## Changes that touch this app

| Change | Release | Used here? | Handled by | Check |
|---|---|---|---|---|
| Components without `changeDetection` become `OnPush` | 22 | `src/app/app.component.ts` | migration adds `Eager` | tests, browser |
| TypeScript minimum 5.8 / 5.9 / 6.0 | 20–22 | `package.json` | `ng update` | build |
| New `nullishCoalescingNotNullable`, `optionalChainNotNullable` diagnostics | 22 | `tsconfig.app.json`, `tsconfig.spec.json` | migration disables them | build |
| Zone change detection is no longer provided by default | 21 | `src/app/app.config.ts` already calls `provideZoneChangeDetection` | nothing needed | browser |
| `TestBed` rethrows errors and fakes `PlatformLocation` | 20, 21 | `app.component.spec.ts` | nothing expected | tests |
| Unused component styles are removed | 22 | single component | nothing needed | screenshot |
| `istanbul-lib-instrument` optional peer for Karma coverage | 22 | Karma | migration adds it | tests |
| `platform-browser-dynamic`, `@angular/animations` deprecated | 20 | in `package.json`, not imported by `src` | follow-up | — |
| Webpack builders in `build-angular` deprecated | 22 | `angular.json` | follow-up (`use-application-builder`) | — |

## Considered and not used

SSR and `BootstrapContext`, HttpClient, forms, router behaviour (`routes` is empty), `ComponentFactory`, `InjectFlags`, `TestBed.get`/`flushEffects`, ICU/i18n, template `in`/`void`/`data-*` bindings, Hammer.js, elements, upgrade/AngularJS, Less, animations callbacks, Jest and web-test-runner builders.

## Found along the way (not part of the upgrade)

`src/app/app.module.ts` and `faro-initializer.ts` are not compiled: nothing imports them, `faroInitializer` is not imported in the module, and `@grafana/faro-web-sdk` is not a dependency. Left unchanged.

## Verification

`npm ci`, build, Karma tests and `scripts/e2e.sh` (production build in headless Chrome: rendered text, no console output) after every stage; screenshot, bundle sizes and `npm audit` compared with [baseline/](baseline/).

## Out of scope

Optional migrations (new build system, Vitest, control flow, zoneless).

## Result (2026-12-05)

All three stages passed. Snapshots are in [after/](after/).

| | 19.1.4 | 22.3.2 |
|---|---|---|
| Karma tests | 3 pass | 3 pass |
| Browser check and screenshot | pass | pass, screenshot byte-identical |
| Initial bundle, raw / transfer | 242.58 kB / 68.00 kB | 255.90 kB / 71.64 kB |
| `npm audit`, all dependencies | 84 (6 critical, 39 high) | 21 (0 critical, 12 high) |
| `npm audit --omit=dev` | not recorded | 0 |

`ng serve` was checked only for serving the page and `main.js`.

### Follow-ups

- Done afterwards: moved to the `@angular/build` builders (including `@angular/build:karma`) and removed `@angular/animations` and `@angular/platform-browser-dynamic`. Tests, browser check and screenshot still pass, bundle size is unchanged, `ng serve` renders in headless Chrome, and `npm audit` fell to 18 (0 critical, 10 high; 0 in production dependencies).
- Karma to Vitest migration (`ng update @angular/cli --name migrate-karma-to-vitest`) not done.
- Settings the migrations added to keep old behaviour: `ChangeDetectionStrategy.Eager` on `AppComponent`, two suppressed template diagnostics in both `tsconfig` files, schematic naming defaults in `angular.json`.

## Faro (added after the upgrade)

Faro was never wired in (see "Found along the way"). It now starts from `main.ts`, with an Alloy receiver in Compose. `app.module.ts` is deleted. Initial bundle: 255.90 → 381.45 kB raw, 71.64 → 109.04 kB transfer. Verified against Alloy v1.22.0 and Loki 3.5.2 in a separate Compose project: page load, web vitals, session, a console error and an uncaught error arrived in Loki. The full Compose stack and the Grafana view were not checked.

Browser tracing (added next): the starter page was replaced by a send form, with `@grafana/faro-web-tracing` and an `/api` dev proxy. Initial bundle 448.53 kB raw, 125.94 kB transfer. With producer, consumer and their dependencies in a separate Compose project, `scripts/trace-check.mjs` found one trace spanning frontend, producer and consumer in Tempo, and Alloy logged no errors.
