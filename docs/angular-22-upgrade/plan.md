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
