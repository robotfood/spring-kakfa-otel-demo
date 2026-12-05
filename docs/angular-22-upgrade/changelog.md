# Angular 19.1.4 -> 22.3.2

> WARNING: cli changelog has no 22.3.2 entry (its newest is 22.3.0); framework and CLI patch numbers differ

## Major 19

### Breaking Changes: framework 19.2.15

### core

- The server-side bootstrapping process has been changed to eliminate the reliance on a global platform injector.

  Before:

  ```ts
  const bootstrap = () => bootstrapApplication(AppComponent, config);
  ```

  After:

  ```ts
  const bootstrap = (context: BootstrapContext) =>
    bootstrapApplication(AppComponent, config, context);
  ```

  A schematic is provided to automatically update `main.server.ts` files to pass the `BootstrapContext` to the `bootstrapApplication` call.

  In addition, `getPlatform()` and `destroyPlatform()` will now return `null` and be a no-op respectively when running in a server environment.

### Breaking Changes: framework 19.2.19

### core
- Angular now only applies known attributes from HTML in translated ICU content. Unknown attributes are dropped and not rendered.
  
  (cherry picked from commit 03da204b6daa5e4583e0d0968c2107390bbd8235)

### Breaking Changes: cli 19.2.16

### @angular/ssr

- The server-side bootstrapping process has been changed to eliminate the reliance on a global platform injector.

  Before:

  ```ts
  const bootstrap = () => bootstrapApplication(AppComponent, config);
  ```

  After:

  ```ts
  const bootstrap = (context: BootstrapContext) =>
    bootstrapApplication(AppComponent, config, context);
  ```

### Features: framework 19.x

- **common**: introduce experimental `httpResource` ([#59876](https://github.com/angular/angular/pull/59876)) (19.2.0)
- **compiler**: Add Skip Hydration diagnostic. ([#59576](https://github.com/angular/angular/pull/59576)) (19.2.0)
- **compiler**: support untagged template literals in expressions ([#59230](https://github.com/angular/angular/pull/59230)) (19.2.0)
- **core**: pass signal node to throwInvalidWriteToSignalErrorFn ([#59600](https://github.com/angular/angular/pull/59600)) (19.2.0)
- **core**: support default value in `resource()` ([#59655](https://github.com/angular/angular/pull/59655)) (19.2.0)
- **core**: support streaming resources ([#59573](https://github.com/angular/angular/pull/59573)) (19.2.0)
- **core**: support TypeScript 5.8 ([#59830](https://github.com/angular/angular/pull/59830)) (19.2.0)
- **forms**: support type set in form validators ([#45793](https://github.com/angular/angular/pull/45793)) (19.2.0)
- **migrations**: add migration to convert templates to use self-closing tags ([#57342](https://github.com/angular/angular/pull/57342)) (19.2.0)

### Features: cli 19.x

- **@angular-devkit/build-angular**: add aot option to jest (19.2.0)
- **@angular-devkit/build-angular**: add aot option to karma (19.2.0)
- **@angular-devkit/build-angular**: add aot to WTR schema (19.2.0)
- **@angular/build**: add application builder karma testing to package (19.2.0)
- **@angular/ssr**: Add support for route matchers with fine-grained render mode control (19.2.0)
- **@angular/ssr**: introduce BootstrapContext for isolated server-side rendering (19.2.16)

## Major 20

### framework 20.0.0 released 2025-05-28

### Breaking Changes: framework 20.0.0

### common

- Using the `Y` formatter (week-numbering year) without also including `w` (week number) is now detected as suspicious date pattern, as `y` is typically intended.
- `AsyncPipe` now directly catches unhandled errors in
  subscriptions and promises and reports them to the application's
  `ErrorHandler`. For Zone-based applications, these errors would have
  been caught by ZoneJS and reported to `ErrorHandler` so the result is
  generally the same. The change to the exact mechanism for reporting can
  result in differences in test environments that will require test
  updates.

### compiler

- 'in' in an expression now refers to the operator
- `void` in an expression now refers to the operator

  Previously an expression in the template like `{{void}}` referred to a
  property on the component class. After this change it now refers to the
  `void` operator, which would make the above example invalid. If you have
  existing expressions that need to refer to a property named `void`,
  change the expression to use `this.void` instead: `{{this.void}}`.

- Parenthesis are always respected.

  This can lead to runtime breakages when a nullish coalescing operator is nested within parentheses.
  eg. `{{ (foo?.bar).baz }}` will throw if `foo` is nullish. This is the same behavior as native JavaScript.

### core

- TypeScript versions less than 5.8 are no longer supported.
- the `TestBed.flushEffects()` was removed - use
  the `TestBed.tick()` instead.
- `provideExperimentalCheckNoChangesForDebug` has several
  breaking changes:
  - It is renamed to `provideCheckNoChangesConfig`
  - The behavior applies to _all_ checkNoChanges runs
  - The `useNgZoneOnStable` option is removed. This wasn't found to be generally
    more useful than `interval`
- `provideExperimentalZonelessChangeDetection` is
  renamed to `provideZonelessChangeDetection` as it is now "Developer
  Preview" rather than "Experimental".
- - `InjectFlags` has been removed.
  - `inject` no longer accepts `InjectFlags`.
  - `Injector.get` no longer accepts `InjectFlags`.
  - `EnvironmentInjector.get` no longer accepts `InjectFlags`.
  - `TestBed.get` no longer accepts `InjectFlags`.
  - `TestBed.inject` no longer accepts `InjectFlags`.
- - `TestBed.get` has been removed. Use `TestBed.inject` instead.
- afterRender was renamed to afterEveryRender.
- - Angular no longer supports Node.js v18.
  - Node.js versions 22.0 to 22.10 are also no longer supported.

  Before upgrading to Angular v20, ensure the Node.js version is at least 20.11.1.
  For the full list of supported versions, visit: https://angular.dev/reference/versions

- `PendingTasks.run` no longer returns the result of the
  async function. If this behavior is desired, it can be re-implemented
  manually with the `PendingTasks.add`. Be aware, however, that promise rejections
  will need to be handled or they can cause the node process to shut down
  when using SSR.
- Uncaught errors in listeners which were previously only reported to
  `ErrorHandler` are now also reported to Angular's internal error
  handling machinery. For tests, this means that the error will be
  rethrown by default rather than only logging the error. Developers
  should fix these errors, catch them in the test if the test is
  intentionally covering an error case, or use `rethrowApplicationErrors:
false` in `configureTestingModule` as a last resort.
- The `any` overload has been removed from
  `injector.get`. It now only supports `ProviderToken<T>` and (deprecated
  since v4) `string`.
- Animations are guaranteed to be flushed when Angular
  runs automatic change detection or manual calls to `ApplicationRef.tick`.
  Prior to this change, animations would not be flushed in some situations
  if change detection did not run on any views attached to the
  application. This change can affect tests which may rely on the old
  behavior, often by making assertions on DOM elements that should have
  been removed but weren't because DOM removal is delayed until animations
  are flushed.
- `ApplicationRef.tick` will no longer catch and report
  errors to the application `ErrorHandler`. Errors will instead be thrown out of
  the method and will allow callers to determine how to handle these
  errors, such as aborting follow-up work or reporting the error and
  continuing.
- This commit deprecates `ng-reflect-*` attributes and updates the runtime to stop producing them by default. Please refactor application and test code to avoid relying on `ng-reflect-*` attributes.

  To enable a more seamless upgrade to v20, we've added the `provideNgReflectAttributes()` function (can be imported from the `@angular/core` package), which enables the mode in which Angular would be producing those attribites (in dev mode only). You can add the `provideNgReflectAttributes()` function to the list of providers within the bootstrap call.

### router

- The `RedirectFn` can now return `Observable` or
  `Promise`. Any code that directly calls functions returning this type
  may need to be adjusted to account for this.
- Several methods in the public API of the Router which
  required writable arrays have now been updated to accept readonly
  arrays when no mutations are done.
- The guards arrays on `Route` no longer include `any` in
  the type union. The union includes functions for the functional guards
  as well as a type matching `Injector.get`: `ProviderToken<T>|string`.
  Note that string is still deprecated on both the route guards and
  `Injector.get`.

### Deprecations: framework 20.0.0

### core

- `ngIf`/`ngFor`/`ngSwitch` are deprecated. Use the control flow blocks instead (`@for`/`@if`/`@switch`).

### platform-browser

- All entries of the `@angular/platform-browser-dynamic`
- HammerJS support is deprecated and will be removed in a future major version.

### platform-server

- `@angular/platform-server/testing`

  Use e2e tests to verify SSR behavior instead.

### Deprecations: framework 20.2.0

### animations

- @angular/animations

### core

- @angular/animations

### router

- The Router.getCurrentNavigation method is deprecated. Use the Router.currentNavigation signal instead.
- The Router.getCurrentNavigation method is deprecated. Use the Router.currentNavigation signal instead.

### Breaking Changes: framework 20.3.0

### core

- The server-side bootstrapping process has been changed to eliminate the reliance on a global platform injector.

  Before:

  ```ts
  const bootstrap = () => bootstrapApplication(AppComponent, config);
  ```

  After:

  ```ts
  const bootstrap = (context: BootstrapContext) =>
    bootstrapApplication(AppComponent, config, context);
  ```

  A schematic is provided to automatically update `main.server.ts` files to pass the `BootstrapContext` to the `bootstrapApplication` call.

  In addition, `getPlatform()` and `destroyPlatform()` will now return `null` and be a no-op respectively when running in a server environment.

  (cherry picked from commit 8bf80c9d2314b4f2bcf3df83ae01552a6fc49834)

### Breaking Changes: framework 20.3.17

### core
- Angular now only applies known attributes from HTML in translated ICU content. Unknown attributes are dropped and not rendered.
  
  (cherry picked from commit 03da204b6daa5e4583e0d0968c2107390bbd8235)

### Deprecations: framework 20.3.25

### platform-server
- XHR support in `@angular/platform-server` is deprecated. Use standard `fetch` APIs instead.

### cli 20.0.0 released 2025-05-28

### Breaking Changes: cli 20.0.0

### @angular/cli

- Node.js v18 is no longer supported with Angular.

  Before updating a project to Angular v20, the Node.js version must be
  at least 20.11.1. For the full list of supported Node.js versions,
  see https://angular.dev/reference/versions.

- Node.js versions from 22.0 to 22.10 are no longer supported

### @schematics/angular

- `--server-routing` option has been removed from several schematics. Server routing will be used when using the application builder.

### @angular-devkit/schematics

- The `NodePackageLinkTask` has been removed without a replacement. Create a custom task if needed.

  Note: This does not affect application developers.

### @angular/build

- TypeScript versions less than 5.8 are no longer supported.

### Breaking Changes: cli 20.3.0

### @angular/ssr

- The server-side bootstrapping process has been changed to eliminate the reliance on a global platform injector.

  Before:

  ```ts
  const bootstrap = () => bootstrapApplication(AppComponent, config);
  ```

  After:

  ```ts
  const bootstrap = (context: BootstrapContext) =>
    bootstrapApplication(AppComponent, config, context);
  ```

### Features: framework 20.x

- **common**: accept undefined inputs in NgTemplateOutlet ([#61404](https://github.com/angular/angular/pull/61404)) (20.0.0)
- **common**: Allow passing ScrollOptions to ViewportScroller ([#61002](https://github.com/angular/angular/pull/61002)) (20.0.0)
- **common**: throw error for suspicious date patterns ([#59798](https://github.com/angular/angular/pull/59798)) (20.0.0)
- **compiler**: add extended diagnostic for uninvoked track function on `@for` blocks ([#60495](https://github.com/angular/angular/pull/60495)) (20.0.0)
- **compiler**: support exponentiation operator in templates ([#59894](https://github.com/angular/angular/pull/59894)) (20.0.0)
- **compiler**: support tagged template literals in expressions ([#59947](https://github.com/angular/angular/pull/59947)) (20.0.0)
- **compiler**: support the `in` keyword in Binary expression ([#58432](https://github.com/angular/angular/pull/58432)) (20.0.0)
- **compiler**: support void operator in templates ([#59894](https://github.com/angular/angular/pull/59894)) (20.0.0)
- **compiler-cli**: add extended diagnostic for invalid nullish coalescing ([#60279](https://github.com/angular/angular/pull/60279)) (20.0.0)
- **compiler-cli**: detect missing structural directive imports ([#59443](https://github.com/angular/angular/pull/59443)) (20.0.0)
- **compiler-cli**: support type checking of host bindings ([#60267](https://github.com/angular/angular/pull/60267)) (20.0.0)
- **core**: add hook for producer creation side effects ([#60333](https://github.com/angular/angular/pull/60333)) (20.0.0)
- **core**: add input binding support to dynamically-created components ([#60137](https://github.com/angular/angular/pull/60137)) (20.0.0)
- **core**: Add provider which reports unhandled errors on window to ErrorHandler ([#60704](https://github.com/angular/angular/pull/60704)) (20.0.0)
- **core**: add support for two-way bindings on dynamically-created components ([#60342](https://github.com/angular/angular/pull/60342)) (20.0.0)
- **core**: add the ability to apply directives to dynamically-created components ([#60137](https://github.com/angular/angular/pull/60137)) (20.0.0)
- **core**: drop support for TypeScript older than 5.8 ([#60197](https://github.com/angular/angular/pull/60197)) (20.0.0)
- **core**: emit template function for template related profiler hooks ([#60174](https://github.com/angular/angular/pull/60174)) (20.0.0)
- **core**: export signalGetFn from signal primitives ([#60497](https://github.com/angular/angular/pull/60497)) (20.0.0)
- **core**: Expose `Injector.destroy` on `Injector` created with `Injector.create` ([#60054](https://github.com/angular/angular/pull/60054)) (20.0.0)
- **core**: expose performance data in Chrome DevTools ([#60789](https://github.com/angular/angular/pull/60789)) (20.0.0)
- **core**: introduce new DI profiling event ([#60158](https://github.com/angular/angular/pull/60158)) (20.0.0)
- **core**: introduce TestBed.tick() ([#60993](https://github.com/angular/angular/pull/60993)) (20.0.0)
- **core**: mark `toObservable` as stable ([#60449](https://github.com/angular/angular/pull/60449)) (20.0.0)
- **core**: mark linkedSignal API as public ([#60865](https://github.com/angular/angular/pull/60865)) (20.0.0)
- **core**: mark the toSignal API as stable ([#60442](https://github.com/angular/angular/pull/60442)) (20.0.0)
- **core**: move `provideExperimentalCheckNoChangesForDebug` to `provideCheckNoChangesConfig` ([#60906](https://github.com/angular/angular/pull/60906)) (20.0.0)
- **core**: move DOCUMENT token into core ([#60663](https://github.com/angular/angular/pull/60663)) (20.0.0)
- **core**: Move zoneless change detection to dev preview ([#60748](https://github.com/angular/angular/pull/60748)) (20.0.0)
- **core**: remove InjectFlags from public API ([#60318](https://github.com/angular/angular/pull/60318)) (20.0.0)
- **core**: remove TestBed.get ([#60414](https://github.com/angular/angular/pull/60414)) (20.0.0)
- **core**: rename afterRender to afterEveryRender and stabilize ([#60999](https://github.com/angular/angular/pull/60999)) (20.0.0)
- **core**: stabilize incremental hydration api ([#60888](https://github.com/angular/angular/pull/60888)) (20.0.0)
- **core**: stabilize linkedSignal API ([#60741](https://github.com/angular/angular/pull/60741)) (20.0.0)
- **core**: Stabilize PendingTasks Injectable ([#60716](https://github.com/angular/angular/pull/60716)) (20.0.0)
- **core**: stabilize withI18nSupport() api ([#60889](https://github.com/angular/angular/pull/60889)) (20.0.0)
- **core**: support listening to outputs on dynamically-created components ([#60137](https://github.com/angular/angular/pull/60137)) (20.0.0)
- **core**: update Node.js version support ([#60545](https://github.com/angular/angular/pull/60545)) (20.0.0)
- **forms**: add markAllAsDirty to AbstractControl ([#58663](https://github.com/angular/angular/pull/58663)) (20.0.0)
- **forms**: Allow to reset a form without emitting events ([#60354](https://github.com/angular/angular/pull/60354)) (20.0.0)
- **http**: add keepalive support for fetch requests ([#60621](https://github.com/angular/angular/pull/60621)) (20.0.0)
- **router**: Add ability to directly abort a navigation ([#60380](https://github.com/angular/angular/pull/60380)) (20.0.0)
- **router**: add asynchronous redirects ([#60863](https://github.com/angular/angular/pull/60863)) (20.0.0)
- **router**: Allow resolvers to read resolved data from ancestors ([#59860](https://github.com/angular/angular/pull/59860)) (20.0.0)
- **router**: support custom elements for RouterLink ([#60290](https://github.com/angular/angular/pull/60290)) (20.0.0)
- **common**: add support for a custom EnvironmentInjector to NgComponentOutlet directive ([#54764](https://github.com/angular/angular/pull/54764)) (20.1.0)
- **common**: support decoding in NgOptimizedImage ([#61905](https://github.com/angular/angular/pull/61905)) (20.1.0)
- **compiler**: add support for new binary assignment operators ([#62064](https://github.com/angular/angular/pull/62064)) (20.1.0)
- **compiler-cli**: add experimental support for fast type declaration emission ([#61334](https://github.com/angular/angular/pull/61334)) (20.1.0)
- **compiler-cli**: support host directives with direct external references in fast type declaration emission ([#61469](https://github.com/angular/angular/pull/61469)) (20.1.0)
- **core**: Add `destroyed` property on `DestroyRef` ([#61849](https://github.com/angular/angular/pull/61849)) (20.1.0)
- **core**: Add `destroyed` property to `EnvironmentInjector` ([#61951](https://github.com/angular/angular/pull/61951)) (20.1.0)
- **core**: support bindings in TestBed ([#62040](https://github.com/angular/angular/pull/62040)) (20.1.0)
- **http**: add cache & priority support for fetch requests in httpResource ([#62301](https://github.com/angular/angular/pull/62301)) (20.1.0)
- **http**: add credentials support for fetch requests in httpResource ([#62390](https://github.com/angular/angular/pull/62390)) (20.1.0)
- **http**: add keepalive support for fetch requests in httpResource ([#61833](https://github.com/angular/angular/pull/61833)) (20.1.0)
- **http**: add mode & redirect for fetch request in httpResource ([#62337](https://github.com/angular/angular/pull/62337)) (20.1.0)
- **http**: Add support for fetch credentials options in HttpClient ([#62354](https://github.com/angular/angular/pull/62354)) (20.1.0)
- **http**: add support for fetch mode and redirect options in HttpClient ([#62315](https://github.com/angular/angular/pull/62315)) (20.1.0)
- **http**: Add support for fetch request cache and priority options ([#61766](https://github.com/angular/angular/pull/61766)) (20.1.0)
- **http**: add timeout option on httpResource. ([#62326](https://github.com/angular/angular/pull/62326)) (20.1.0)
- **http**: Add timeout option to HTTP requests ([#57194](https://github.com/angular/angular/pull/57194)) (20.1.0)
- **http**: add warning when withCredentials overrides explicit credentials ([#62383](https://github.com/angular/angular/pull/62383)) (20.1.0)
- **language-service**: add semantic tokens for templates ([#60260](https://github.com/angular/angular/pull/60260)) (20.1.0)
- **language-service**: Support importing the external module's export about the angular metadata. ([#61122](https://github.com/angular/angular/pull/61122)) (20.1.0)
- **language-service**: support to fix missing required inputs diagnostic ([#50911](https://github.com/angular/angular/pull/50911)) (20.1.0)
- **router**: Run `loadComponent` and `loadChildren` functions in the route's injection context ([#62133](https://github.com/angular/angular/pull/62133)) (20.1.0)
- **service-worker**: support notification closes ([#61442](https://github.com/angular/angular/pull/61442)) (20.1.0)
- **service-worker**: support push subscription changes ([#61856](https://github.com/angular/angular/pull/61856)) (20.1.0)
- **compiler-cli**: add diagnostic for uninvoked functions in text interpolation ([#59191](https://github.com/angular/angular/pull/59191)) (20.2.0)
- **core**: add enter and leave animation instructions ([#62682](https://github.com/angular/angular/pull/62682)) (20.2.0)
- **core**: add option to infer the tag names of components in tests ([#62283](https://github.com/angular/angular/pull/62283)) (20.2.0)
- **core**: Promote zoneless to stable ([#62699](https://github.com/angular/angular/pull/62699)) (20.2.0)
- **core**: render ARIA property bindings as attributes ([#62630](https://github.com/angular/angular/pull/62630)) (20.2.0)
- **core**: support `as` aliases on `else if` blocks ([#63047](https://github.com/angular/angular/pull/63047)) (20.2.0)
- **core**: support TypeScript 5.9 ([#62541](https://github.com/angular/angular/pull/62541)) (20.2.0)
- **forms**: add support for pushing an array of controls to formarray ([#57102](https://github.com/angular/angular/pull/57102)) (20.2.0)
- **http**: Add redirected property to HttpResponse and HttpErrorResponse ([#62675](https://github.com/angular/angular/pull/62675)) (20.2.0)
- **http**: add referrer & integrity support for fetch requests in httpResource ([#62461](https://github.com/angular/angular/pull/62461)) (20.2.0)
- **http**: Add support for fetch referrer & integrity options in HttpClient ([#62417](https://github.com/angular/angular/pull/62417)) (20.2.0)
- **language-service**: support auto-import for attribute completions ([#62797](https://github.com/angular/angular/pull/62797)) (20.2.0)
- **language-service**: support to report the deprecated API in the template ([#62054](https://github.com/angular/angular/pull/62054)) (20.2.0)
- **platform-browser**: Warns on conflicting hydration and blocking navigation ([#62963](https://github.com/angular/angular/pull/62963)) (20.2.0)
- **router**: add a `currentNavigation` signal to the `Router` service. ([#62971](https://github.com/angular/angular/pull/62971)) (20.2.0)
- **router**: add a currentNavigation signal to the Router service. ([#63011](https://github.com/angular/angular/pull/63011)) (20.2.0)
- **service-worker**: add messageerror event handling and logging ([#62834](https://github.com/angular/angular/pull/62834)) (20.2.0)
- **service-worker**: Adds for type in provideServiceWorker ([#62831](https://github.com/angular/angular/pull/62831)) (20.2.0)
- **service-worker**: Adds support for updateViaCache in provideServiceWorker ([#62721](https://github.com/angular/angular/pull/62721)) (20.2.0)
- **service-worker**: Improves storage full detection in data caching ([#62737](https://github.com/angular/angular/pull/62737)) (20.2.0)
- **service-worker**: Logs unhandled promise rejections in service worker ([#63059](https://github.com/angular/angular/pull/63059)) (20.2.0)
- **service-worker**: notify clients about version failures ([#62718](https://github.com/angular/angular/pull/62718)) (20.2.0)
- **core**: introduce `BootstrapContext` for improved server bootstrapping ([#63636](https://github.com/angular/angular/pull/63636)) (20.3.0)

### Features: cli 20.x

- **@schematics/angular**: Add global error listeners to new app generation (20.0.0)
- **@schematics/angular**: add migration to update `moduleResolution` to `bundler` (20.0.0)
- **@schematics/angular**: add migrations for server rendering updates (20.0.0)
- **@schematics/angular**: Add prompt for new apps to be zoneless (20.0.0)
- **@schematics/angular**: add update migration to keep previous style guide generation behavior (20.0.0)
- **@schematics/angular**: directly use `@angular/build` in new projects (20.0.0)
- **@schematics/angular**: generate applications using TypeScript project references (20.0.0)
- **@schematics/angular**: generate libraries using TypeScript project references (20.0.0)
- **@schematics/angular**: remove `--server-routing` option (20.0.0)
- **@schematics/angular**: use TypeScript module preserve option for new projects (20.0.0)
- **@angular/build**: add experimental vitest browser support to unit-testing (20.0.0)
- **@angular/build**: add experimental vitest unit-testing support (20.0.0)
- **@angular/build**: allow control of source map sources content for application builds (20.0.0)
- **@angular/build**: drop support for TypeScript older than 5.8 (20.0.0)
- **@angular/build**: expand browser support policy to widely available Baseline (20.0.0)
- **@angular/build**: integrate Chrome automatic workspace folders (20.0.0)
- **@angular/build**: support a default outputPath option for applications (20.0.0)
- **@angular/build**: support custom resolution conditions with applications (20.0.0)
- **@angular/build**: Support Sass package importers (20.0.0)
- **@angular/ssr**: expose `provideServerRendering` and remove `provideServerRouting` (20.0.0)
- **@angular/ssr**: stabilize `AngularNodeAppEngine`, `AngularAppEngine`, and `provideServerRouting` APIs (20.0.0)
- **@angular/cli**: add initial MCP server implementation (20.1.0)
- **@schematics/angular**: use signal in app component (20.1.0)
- **@angular-devkit/build-angular**: provide partial custom postcss configuration support (20.1.0)
- **@angular/build**: add code coverage reporters option for unit-test (20.1.0)
- **@angular/build**: add dataurl, base64 loaders (20.1.0)
- **@angular/cli**: add --experimental-tool option to mcp command (20.2.0)
- **@angular/cli**: add --local-only option to mcp command (20.2.0)
- **@angular/cli**: add --read-only option to mcp command (20.2.0)
- **@angular/cli**: add modernize tool to the MCP server (20.2.0)
- **@schematics/angular**: add migration to remove default Karma configurations (20.2.0)
- **@schematics/angular**: add schematics to generate ai context files. (20.2.0)
- **@angular/build**: add headless mode for vitest browser mode (20.2.0)
- **@angular/ssr**: introduce BootstrapContext for isolated server-side rendering (20.3.0)

## Major 21

### framework 21.0.0 released 2025-11-19
[Blog post "Announcing Angular v21"](http://goo.gle/angular-v21-blog).

### Breaking Changes: framework 21.0.0

### common

- (test only) - `TestBed` now provides a fake `PlatformLocation`
  implementation that supports the Navigation API. This may break some
  tests, though we have not observed any failures internally. You can revert to the
  old default for `TestBed` by providing the `MockPlatformLocation` from
  `@angular/common/testing` in your providers:
  `{provide: PlatformLocation, useClass: MockPlatformLocation}`
- `ngComponentOutletContent` is now of type `Node[][] | undefined` instead of `any[][] | undefined`.
- NgModuleFactory has been removed, use NgModule instead.

### compiler-cli

- - Previously hidden type issues in host bindings may show up in your builds. Either resolve the type issues or set `"typeCheckHostBindings": false` in the `angularCompilerOptions` section of your tsconfig.
- The Angular compiler now produces an error when the
  the `emitDeclarationOnly` TS compiler option is enabled as this mode is
  not supported.

### core

- The server-side bootstrapping process has been changed to eliminate the reliance on a global platform injector.

  Before:

  ```ts
  const bootstrap = () => bootstrapApplication(AppComponent, config);
  ```

  After:

  ```ts
  const bootstrap = (context: BootstrapContext) =>
    bootstrapApplication(AppComponent, config, context);
  ```

  A schematic is provided to automatically update `main.server.ts` files to pass the `BootstrapContext` to the `bootstrapApplication` call.

  In addition, `getPlatform()` and `destroyPlatform()` will now return `null` and be a no-op respectively when running in a server environment.

- Using a combination of `provideZoneChangeDetection`
  while also removing ZoneJS polyfills will no longer result in the
  internal scheduler being disabled. All Angular applications now
  consistently use the same scheduler, and those with the Zone change detection
  provider include additional automatic scheduling behaviors based on
  NgZone stabilization.
- - TypeScript versions less than 5.9 are no longer supported.
- (test only) - Using `provideZoneChangeDetection` in the
  TestBed providers would previously prevent `TestBed` from rethrowing
  errors as it should. Errors in the test will now be rethrown, regardless
  of the usage of `provideZoneChangeDetection`. Tests should be adjusted to
  prevent or account for these errors. As in previous major versions,
  this behavior can be disabled with `rethrowApplicationErrors: false` in
  `configureTestingModule` as a last resort.
- `ignoreChangesOutsideZone` is no longer available as an
  option for configuring ZoneJS change detection behavior.
- Angular no longer provides a change detection scheduler
  for ZoneJS-based change detection by default. Add
  `provideZoneChangeDetection` to the providers of your
  `bootstrapApplication` function or your `AppModule` (if using
  `bootstrapModule`). This provider addition will be covered by an
  automated migration.
- `moduleId` was removed from `Component` metadata.
- The `interpolation` option on Components has been removed. Only the default `{{ ... }}` is now supported.

### elements

- Fix signal input getter behavior in custom elements.

  Before this change, signal inputs in custom elements required function calls to access their values (`elementRef.newInput()`), while decorator inputs were accessed directly (`elementRef.oldInput`). This inconsistency caused confusion and typing difficulties.

  The getter behavior has been standardized so signal inputs can now be accessed directly, matching the behavior of decorator inputs:

  Before:
  - Decorator Input: `elementRef.oldInput`
  - Signal Input: `elementRef.newInput()`

  After:
  - Decorator Input: `elementRef.oldInput`
  - Signal Input: `elementRef.newInput`

### forms

- This new directive will conflict with existing FormArray directives or formArray inputs on the same element.

### platform-browser

- The deprecated `ApplicationConfig` export from `@angular/platform-browser` has been removed.
  Please import `ApplicationConfig` from `@angular/core` instead.

### router

- `lastSuccessfulNavigation` is now a signal and needs to be invoked
- Router navigations may take several additional
  microtasks to complete. Tests have been found to often be highly
  dependent on the exact timing of navigation completions with respect to
  the microtask queue. The most common fix for tests is to ensure all
  navigations have been completed before making assertions. On rare
  occasions, this can also affect production applications. This can be
  caused by multiple subscriptions to router state throughout the application,
  both of which trigger navigations that happened to not conflict with the
  previous timing.

### upgrade

- `UpgradeAdapter` is no longer available. Use
  `upgrade/static` instead

### zone.js

- IE/Non-Chromium Edge are not supported anymore.

### Deprecations: framework 21.0.0

### http

- `HttpResponseBase.statusText` is deprecated

### Breaking Changes: framework 21.0.6

(affecting only experimental features)
### forms
- The shape of `SignalFormsConfig.classes` has changed
  
  Previously each function in the `classes` map took a `FieldState`. Now
  it takes a `Field` directive.
  
  For example if you previously had:
  ```
  provideSignalFormsConfig({
    classes: {
      'my-valid': (state) => state.valid()
    }
  })
  ```
  
  You would need to update to:
  ```
  provideSignalFormsConfig({
    classes: {
      'my-valid': ({state}) => state().valid()
    }
  })
  ```
  
  (cherry picked from commit 348f149e8b06d6885f54bac4cf03a9481a8b19b7)
- (cherry picked from commit ae0c59028a2f393ea5716bf222db2c38e7a3989f)

### Deprecations: framework 21.1.0

### upgrade
- `VERSION` from `@angular/upgrade` is deprecated. Please use the entry from `@angular/upgrade/static` instead.

### Breaking Changes: framework 21.1.6

### core
- Angular now only applies known attributes from HTML in translated ICU content. Unknown attributes are dropped and not rendered.
  
  (cherry picked from commit 306f367899dfc2e04238fecd3455547b5d54075d)

### Deprecations: framework 21.2.17

### platform-server
- XHR support in `@angular/platform-server` is deprecated. Use standard `fetch` APIs instead.

### cli 21.0.0 released 2025-11-19

### Breaking Changes: cli 21.0.0

### @angular/cli

- The `ng` commands will no longer automatically detect and use `cnpm` as the package manager. As an alternative use the `.npmrc` file to ensure npm uses the cnpm registry.

### @angular/build

- - TypeScript versions older than 5.9 are no longer supported.
- The `javascriptEnabled` option for Less is no longer supported. Projects relying on inline JavaScript within Less files will need to refactor their stylesheets to remove this dependency.

### Features: framework 21.x

- **common**: Add experimental support for the Navigation API ([#63406](https://github.com/angular/angular/pull/63406)) (21.0.0)
- **common**: Support of optional keys for the KeyValue pipe ([#48814](https://github.com/angular/angular/pull/48814)) (21.0.0)
- **common**: update to cldr 47 ([#64032](https://github.com/angular/angular/pull/64032)) (21.0.0)
- **compiler-cli**: Adds diagnostic for misconfigured `@defer` triggers ([#64069](https://github.com/angular/angular/pull/64069)) (21.0.0)
- **compiler-cli**: enable type checking of host bindings by default ([#63654](https://github.com/angular/angular/pull/63654)) (21.0.0)
- **core**: Add migration for zoneless by default. ([#63042](https://github.com/angular/angular/pull/63042)) (21.0.0)
- **core**: Allow passing application providers in `bootstrapModule` options ([#64354](https://github.com/angular/angular/pull/64354)) (21.0.0)
- **core**: introduce `BootstrapContext` for improved server bootstrapping ([#63562](https://github.com/angular/angular/pull/63562)) (21.0.0)
- **core**: make SimpleChanges generic ([#64535](https://github.com/angular/angular/pull/64535)) (21.0.0)
- **core**: support IntersectionObserver options in viewport triggers ([#64130](https://github.com/angular/angular/pull/64130)) (21.0.0)
- **core**: support regular expressions in templates ([#63887](https://github.com/angular/angular/pull/63887)) (21.0.0)
- **forms**: add `debounce()` rule for signal forms (21.0.0)
- **forms**: add experimental signal-based forms ([#63408](https://github.com/angular/angular/pull/63408)) (21.0.0)
- **forms**: Add FormArrayDirective ([#55880](https://github.com/angular/angular/pull/55880)) (21.0.0)
- **forms**: Prevents marking fields as touched/dirty when state is hidden/readonly/disabled ([#63633](https://github.com/angular/angular/pull/63633)) (21.0.0)
- **http**: add referrerPolicy option to HttpResource ([#64283](https://github.com/angular/angular/pull/64283)) (21.0.0)
- **http**: Add reponseType property to HttpResponse and HttpErrorResponse ([#63043](https://github.com/angular/angular/pull/63043)) (21.0.0)
- **http**: add support for fetch referrerPolicy option in HttpClient ([#64116](https://github.com/angular/angular/pull/64116)) (21.0.0)
- **http**: Provide http services in root ([#56212](https://github.com/angular/angular/pull/56212)) (21.0.0)
- **migrations**: add migration to convert ngClass to use class ([#62983](https://github.com/angular/angular/pull/62983)) (21.0.0)
- **migrations**: add migration to convert ngStyle to use style ([#63517](https://github.com/angular/angular/pull/63517)) (21.0.0)
- **migrations**: Adds migration for deprecated router testing module ([#64217](https://github.com/angular/angular/pull/64217)) (21.0.0)
- **migrations**: Adds support for CommonModule to standalone migration ([#64138](https://github.com/angular/angular/pull/64138)) (21.0.0)
- **router**: convert `lastSuccessfulNavigation` to signal ([#63057](https://github.com/angular/angular/pull/63057)) (21.0.0)
- **forms**: add DI option for classes on `Field` directive (21.0.1)
- **forms**: Allows transforms on `FormUiControl` signals (21.0.3)
- **forms**: expose element on signal forms `Field` directive (21.0.4)
- **forms**: redo the signal forms metadata API (21.0.4)
- **forms**: pass field directive to class config (21.0.6)
- **forms**: add `[formField]` directive (21.0.7)
- **common**: Add custom transformations for Cloudflare and Cloudinary image loaders (21.1.0)
- **common**: support custom transformations in ImageKit and Imgix loaders (21.1.0)
- **compiler**: Add support for multiple swich cases matching (21.1.0)
- **core**: Add stability debugging utility (21.1.0)
- **core**: support rest arguments in function calls (21.1.0)
- **core**: support spread elements in array literals (21.1.0)
- **core**: support spread expressions in object literals (21.1.0)
- **forms**: allow focusing bound control from field state (21.1.0)
- **platform-browser**: add `context` to `createApplication` (21.1.0)
- **platform-browser**: resolve JIT resources in `createApplication` (21.1.0)
- **router**: add controls for route cleanup (21.1.0)
- **router**: Add scroll behavior controls on router navigation (21.1.0)
- **router**: Add standalone function to create a comptued for isActive (21.1.0)
- **router**: Execute RunGuardsAndResolvers function in injection context (21.1.0)
- **router**: extend paramters of RedirectFunction to include paramMap and queryParamMap (21.1.0)
- **router**: Publish Router's integration with platform Navigation API as experimental (21.1.0)
- **router**: Support wildcard params with segments trailing ([#64737](https://github.com/angular/angular/pull/64737)) (21.1.0)
- **forms**: Ability to manually register a form field binding in signal forms (21.1.1)
- **forms**: support signal-based schemas in validateStandardSchema (21.1.4)
- **common**: add an 'outlet' injector option for ngTemplateOutlet (21.2.0)
- **common**: Add Location strategies to manage trailing slash on write (21.2.0)
- **common**: support height in ImageLoaderConfig and built-in loaders (21.2.0)
- **compiler**: Add support for the `instanceof` binary operator (21.2.0)
- **compiler**: Exhaustive checks for switch blocks (21.2.0)
- **compiler**: support `AstVisitor.visitEmptyExpr()` (21.2.0)
- **core**: add ChangeDetectionStrategy.Eager alias for Default (21.2.0)
- **core**: add host node to DeferBlockData ([#66546](https://github.com/angular/angular/pull/66546)) (21.2.0)
- **core**: add support for nested animations (21.2.0)
- **core**: add support for TypeScript 6 (21.2.0)
- **core**: resource composition via snapshots (21.2.0)
- **core**: support arrow functions in expressions (21.2.0)
- **forms**: add field param to submit action and onInvalid (21.2.0)
- **forms**: add form directive (21.2.0)
- **forms**: add parsing support to native inputs ([#66917](https://github.com/angular/angular/pull/66917)) (21.2.0)
- **forms**: Add passing focus options to form field (21.2.0)
- **forms**: allow setting submit options at form-level (21.2.0)
- **forms**: introduce parse errors in signal forms (21.2.0)
- **forms**: introduce SignalFormControl for Reactive Forms compatibility (21.2.0)
- **forms**: support binding null to number input ([#66917](https://github.com/angular/angular/pull/66917)) (21.2.0)
- **forms**: update submit function to accept options object (21.2.0)
- **language-server**: Add completions and hover info for inline styles (21.2.0)
- **language-server**: Add folding range support for inline styles (21.2.0)
- **language-server**: Add quick info for inline styles (21.2.0)
- **language-server**: Support client-side file watching via `onDidChangeWatchedFiles` (21.2.0)
- **language-service**: add JSON schema for angularCompilerOptions (21.2.0)
- **language-service**: add linked editing ranges for HTML tag synchronization (21.2.0)
- **router**: Add partial ActivatedRouteSnapshot information to `canMatch` params (21.2.0)
- **router**: Make match options optional in isActive (21.2.0)
- **router**: Update `IsActiveMatchOptions` APIs to accept a Partial (21.2.0)
- **forms**: add 'blur' option to debounce rule (21.2.2)

### Features: cli 21.x

- **@schematics/angular**: Add `addTypeToClassName` option to relevant schematics (21.0.0)
- **@schematics/angular**: add `include` option to jasmine-to-vitest schematic (21.0.0)
- **@schematics/angular**: add AGENTS.md support to ai-config schematic (21.0.0)
- **@schematics/angular**: add Jasmine spy API transformations to jasmine-to-vitest schematic (21.0.0)
- **@schematics/angular**: add matcher transformations to jasmine-to-vitest schematic (21.0.0)
- **@schematics/angular**: add misc transformations to jasmine-to-vitest schematic (21.0.0)
- **@schematics/angular**: add Tailwind CSS option to application schematic and `ng new` (21.0.0)
- **@schematics/angular**: Applications are zoneless by default (21.0.0)
- **@schematics/angular**: configure Vitest for new projects and allow runner choice (21.0.0)
- **@schematics/angular**: introduce initial jasmine-to-vitest unit test refactor schematic (21.0.0)
- **@schematics/angular**: set `packageManager` in `package.json` on new projects (21.0.0)
- **@schematics/angular**: support different file name style guides in `ng new` (21.0.0)
- **@angular/cli**: add `--json` output to `ng version` (21.0.0)
- **@angular/cli**: add advanced filtering to MCP example search (21.0.0)
- **@angular/cli**: add ai-tutor mcp tool (21.0.0)
- **@angular/cli**: add builder info to `list_projects` MCP tool (21.0.0)
- **@angular/cli**: add fallback support for packages without direct `ng add` functionality (21.0.0)
- **@angular/cli**: add style language detection to list_projects tool (21.0.0)
- **@angular/cli**: add unit test framework detection to list_projects tool (21.0.0)
- **@angular/cli**: enhance `ng version` output with more details (21.0.0)
- **@angular/cli**: make documentation search tool version-aware (21.0.0)
- **@angular/cli**: make find_examples tool version-aware (21.0.0)
- **@angular/cli**: make get_best_practices tool version-aware (21.0.0)
- **@angular/cli**: overhaul `ng version` command output (21.0.0)
- **@angular/cli**: promote MCP `find_examples` tool to a stable tool (21.0.0)
- **@angular/cli**: provide detailed peer dependency conflict errors in ng add (21.0.0)
- **@angular/cli**: remove direct support for `cnpm` (21.0.0)
- **@angular/build**: add --list-tests flag to unit-test builder (21.0.0)
- **@angular/build**: add 'filter' option to unit-test builder (21.0.0)
- **@angular/build**: add `browserViewport` option for vitest browser tests (21.0.0)
- **@angular/build**: add advanced coverage options to unit-test builder (21.0.0)
- **@angular/build**: add reporter output file option for unit-test (21.0.0)
- **@angular/build**: allow options for unit test reporters (21.0.0)
- **@angular/build**: support `.test.ts` files by default in unit test builder (21.0.0)
- **@angular/cli**: add 'test' and 'e2e' MCP tools (21.1.0)
- **@angular/cli**: Add "all" as an experimental tool group (21.1.0)
- **@angular/cli**: Add MCP tools for building and running devservers (21.1.0)
- **@angular/cli**: add signal forms lessons (21.1.0)
- **@schematics/angular**: add browserMode option to jasmine-vitest schematic (21.1.0)
- **@schematics/angular**: generate detailed migration report for `refactor-jasmine-vitest` (21.1.0)
- **@angular/build**: directly support ng-packagr in unit-test builder (21.1.0)
- **@angular/build**: disable TestBed teardown during debugging in Vitest (21.1.0)
- **@angular/cli**: add markdown files to Prettier's formatting list (21.2.0)
- **@angular/cli**: automatic formatting files modified by schematics (21.2.0)
- **@angular/cli**: integrate file formatting into update migrations (21.2.0)
- **@angular/cli**: standardize MCP tools around workspace/project options (21.2.0)
- **@schematics/angular**: add a '.prettierrc' file to generated workspaces and add Prettier as dev dependency (21.2.0)
- **@schematics/angular**: add ng-add support for Vitest browser providers (21.2.0)
- **@angular/build**: add headless option to unit-test builder (21.2.0)
- **@angular/build**: run vitest browser with playwright with OS theme (21.2.0)
- **@angular/cli**: support custom port in MCP devserver start tool (21.2.5)

## Major 22

### framework 22.0.0 released 2026-06-03
[Blog post "Announcing Angular v22"](https://goo.gle/angular-v22-blog).

### Breaking Changes: framework 22.0.0

### compiler
- This change will trigger the `nullishCoalescingNotNullable` and `optionalChainNotNullable` diagnostics on exisiting projects.
  You might want to disable those 2 diagnotiscs in your `tsconfig` temporarily.
- data prefixed attribute no-longer bind inputs nor outputs.
- The compiler will throw when there a when inputs, outputs or model are binding to the same input/outputs.
- `in` variables will throw in template expressions.
### compiler-cli
- Elements with multiple matching selectors will now throw at compile time.
### core
- The second arguement of appRef.bootstrap does not accept `any` anymore. Make sure the element you pass is not nullable.
- * TypeScript versions older than 6.0 are no longer supported.
- Leave animations are no longer limited to the element being removed.
- Component with undefined `changeDetection` property are now `OnPush` by default. Specify `changeDetection: ChangeDetectionStrategy.Eager` to keep the previous behavior.
- change AnimationCallbackEvent.animationComplete signature
- `ChangeDetectorRef.checkNoChanges` was removed. In tests use `fixture.detectChanges()` instead.
- `createNgModuleRef` was removed, use `createNgModule` instead
- `ComponentFactoryResolver` and `ComponentFactory` are no longer available. Pass the component class directly to APIs that previously required a factory, such as `ViewContainerRef.createComponent` or use the standalone `createComponentFunction`.
- `ComponentFactoryResolver` and `ComponentFactory` are no longer available. Pass the component class directly to APIs that previously required a factory, such as `ViewContainerRef.createComponent` or use the standalone `createComponent` function.
### forms
- `min` and `max` validation rules no longer support
  string values. Bound values must be numbers or null.
### http
- Use the `HttpXhrBackend` with `provideHttpClient(withXhr)` if you want to keep supporting upload progress reports.
### platform-browser
- This removes styles when they appear to no longer be used by an associated `host`. However other DOM on the page may still be affected by those styles if not leveraging `ViewEncapsulation.Emulated` or if those styles are used by elements outside of Angular, potentially causing other DOM to appear unstyled.
- Hammer.js integration has been removed. Use your own implementation.
### router
- The return type for `TitleStrategy.getResolvedTitleForRoute`
  was previously 'any' while the actual return type could only be either `string`
  or `undefined`. The return type now reflects the possible values correctly.
  Code that reads the value may need to be adjusted.
  
  (cherry picked from commit ad37f52c1212164c51ffcc533067af05c2c33c89)
- The `currentSnapshot` parameter in `CanMatchFn` and the `canMatch` method of the `CanMatch` interface is now required. While this was already the behavior of the Router at runtime, existing class implementations of `CanMatch` must now include the third argument to satisfy the interface.
- paramsInheritanceStrategy now defaults to 'always'
  
  The default value of paramsInheritanceStrategy has been changed from 'emptyOnly' to 'always'. This means that route parameters are inherited from all parent routes by default. To restore the previous behavior, set paramsInheritanceStrategy to 'emptyOnly' in your router configuration.
- `provideRoutes()` has been removed. Use `provideRouter()` or `ROUTES` as multi token if necessary.
### upgrade
- Deprecated `getAngularLib`/`setAngularLib` have been removed use `getAngularJSGlobal`/`setAngularJSGlobal` instead.

### Deprecations: framework 22.0.0

### http
- `withFetch` is now deprecated, it can be safely removed.
- The `reportProgress` option is deprecated please use `reportUploadProgress` &  `reportDownloadProgress` instead.

### Deprecations: framework 22.0.1

### platform-server
- XHR support in `@angular/platform-server` is deprecated. Use standard `fetch` APIs instead.
  (cherry picked from commit 8446e46f8bc33bd4419fa7f6106b8d117ca2e099)

### Deprecations: framework 22.1.0

### http
- `HttpClient.jsonp`, `HttpClientJsonpModule`, and related JSONP classes/functions are deprecated. Use standard HTTP requests instead.

### cli 22.0.0 released 2026-06-03

### Breaking Changes: cli 22.0.0

- Node.js v20 is no longer supported. The minimum supported Node.js versions are now v22.22.0 and v24.13.1.
- The `@angular-devkit/architect-cli` package is no longer available. The `architect` CLI tool has been moved to the `@angular-devkit/architect` package.
- The experimental `@angular-devkit/build-angular:jest` and `@angular-devkit/build-angular:web-test-runner` builders have been removed.

### @angular/build

- The `@angular/build:dev-server (ng serve)` now assigns the highest priority to the `PORT` environment variable. This value will override any port configurations specified in `angular.json` or via the `--port` command-line flag. This includes the default port 4200.
- `istanbul-lib-instrument` is now an optional peer dependency.
  Projects using karma with code coverage enabled will need to ensure that istanbul-lib-instrument is installed. Note: `ng update` will automatically add this dependency during the update process.

### @angular/ssr

- The server no longer falls back to Client-Side Rendering (CSR) when a request fails host validation. Requests with unrecognized 'Host' headers will now return a 400 Bad Request status code. Users must ensure all valid hosts are correctly configured in the 'allowedHosts' option.

### Deprecations: cli 22.0.0

### @angular-devkit/build-angular

- Webpack builders in build-angular are deprecated. Use @angular/build builders instead.

### @angular-devkit/build-webpack

- Webpack builders in build-webpack are deprecated. Use @angular/build builders instead.

### @angular/ssr

- CommonEngine APIs are deprecated in favor of AngularNodeAppEngine or AngularAppEngine.

### @ngtools/webpack

- @ngtools/webpack loader and plugin are deprecated. Use @angular/build instead.

### Deprecations: cli 22.1.0

### @angular-devkit/core

- `stringToFileBuffer` and `fileBufferToString` are deprecated. Use standard Web APIs (`TextEncoder` and `TextDecoder`) instead.

  Internal usages within the repository have been removed and replaced with standard Web APIs. The public API golden file for `@angular-devkit/core` has been updated to reflect the deprecations.

### Deprecations: cli 22.2.0

### @angular/build

- The `splitting` option in the unit-test builder is deprecated as it is no longer needed with Vitest 5.

  Disabling code splitting is no longer necessary with Vitest 5, as the issue where shared-module exports were uninitialized in class-field initializers under JSDOM has been resolved.

### Deprecations: cli 22.3.0

### @schematics/angular

- The `testRunner` option in the `application`, `library`, and `ng-new` schematics is deprecated. New projects will only be configured with Vitest in a future version.

### @angular/build

- The `ng-packagr` builder (`@angular/build:ng-packagr`) and its programmatic APIs (`executeNgPackagrBuilder` and `NgPackagrBuilderOptions`) are deprecated. Use the `@angular/build:library` builder instead.

### Features: framework 22.x

- **compiler**: allow safe navigation to correctly narrow down nullables (22.0.0)
- **compiler**: Angular expressions with optional chaining returns `undefined` (22.0.0)
- **compiler**: Support comments in html element. (22.0.0)
- **compiler-cli**: add support for Node.js 26.0.0 (22.0.0)
- **compiler-cli**: Adds warning for prefetch without main defer trigger (22.0.0)
- **compiler-cli**: support external TCBs with copied content in specific mode (22.0.0)
- **core**: add `IdleRequestOptions` support to `IdleService` (22.0.0)
- **core**: add `provideWebMcpTools` (22.0.0)
- **core**: Add a `injectAsync` helper function (22.0.0)
- **core**: Add a schematics to migrate `provideHttpClient` to keep using the `HttpXhrBackend` implementation. (22.0.0)
- **core**: add ability to cache resources for SSR (22.0.0)
- **core**: Add migration to add `ChangeDetectionStrategy.Eager` where applicable (22.0.0)
- **core**: add special return statuses for resource params (22.0.0)
- **core**: add TestBed.getFixture (22.0.0)
- **core**: allow debouncing signals (22.0.0)
- **core**: Allow other expression for exhaustive typechecking (22.0.0)
- **core**: allow synchronous values for stream Resources (22.0.0)
- **core**: bootstrap via `ApplicationRef` with config (22.0.0)
- **core**: de-duplicate host directives (22.0.0)
- **core**: drop support for TypeScript 5.9 (22.0.0)
- **core**: enhance profiling with documentation URLs (22.0.0)
- **core**: export experimental `declareWebMcpTool` support (22.0.0)
- **core**: implement Angular DI graph in-page AI tool (22.0.0)
- **core**: introduce `@Service` decorator (22.0.0)
- **core**: re-introduce nested leave animations scoped to component boundaries (22.0.0)
- **core**: register AI runtime debugging tools (22.0.0)
- **core**: Set default Component changeDetection strategy to OnPush (22.0.0)
- **core**: support bootstrapping Angular applications underneath shadow roots (22.0.0)
- **core**: support customization of @defer's on idle behavior (22.0.0)
- **core**: Support optional timeout for idle deferred triggers (22.0.0)
- **core**: TestBed.getFixture -> TestBed.getLastFixture and update implementation (22.0.0)
- **core**: Update Testability to use PendingTasks for stability indicator (22.0.0)
- **forms**: add `reloadValidation` to Signal Forms to manually trigger async validation (22.0.0)
- **forms**: add debounce option to validateAsync and validateHttp (22.0.0)
- **forms**: add FieldState.getError() (22.0.0)
- **forms**: graduate signal forms APIs to public API (22.0.0)
- **forms**: shim legacy NG_VALIDATORS into parseErrors for CVA mode ([#67943](https://github.com/angular/angular/pull/67943)) (22.0.0)
- **forms**: support binding `number (22.0.0)
- **forms**: support ngNoCva as an opt-out for ControlValueAccessors (22.0.0)
- **forms**: template & reactive support for FVC (22.0.0)
- **http**: Use `FetchBackend` as default for the `HttpBackend` implementation (22.0.0)
- **language-service**: add angular template inlay hints support (22.0.0)
- **language-service**: add Document Symbols support for Angular templates (22.0.0)
- **language-service**: Add support for idle timeout in defer blocks (22.0.0)
- **migrations**: Add migration for CanMatchFn snapshot parameter ([#67452](https://github.com/angular/angular/pull/67452)) (22.0.0)
- **migrations**: add strictTemplates to tsconfig during ng update (22.0.0)
- **migrations**: Disabling nullishCoalescingNotNullable & optionalChainNotNullable on ng update (22.0.0)
- **migrations**: model + output migrations (22.0.0)
- **platform-browser**: make incremental hydration default behavior (22.0.0)
- **router**: Add `options` optional parameter for `withComponentInputBinding` (22.0.0)
- **router**: add unmatchedInputBehavior option to componentInputBinding (22.0.0)
- **router**: adds browserUrl input support to router links (22.0.0)
- **compiler**: Add an error for --global-foo cases ([#68846](https://github.com/angular/angular/pull/68846)) (22.1.0)
- **compiler**: Disable &apos;--global-&apos; error outside of g3 ([#68846](https://github.com/angular/angular/pull/68846)) (22.1.0)
- **compiler**: Namespace CSS variables to the app ([#68846](https://github.com/angular/angular/pull/68846)) (22.1.0)
- **compiler**: Support css var namespacing in properties ([#68846](https://github.com/angular/angular/pull/68846)) (22.1.0)
- **core**: add custom set option to linkedSignal (22.1.0)
- **core**: Adds deep linking from Performance panel to DevTools (22.1.0)
- **http**: add options to allow caching of credentialed and non-cacheable HTTP requests (22.1.0)
- **language-service**: compile non-exported classes if standalone ([#68454](https://github.com/angular/angular/pull/68454)) (22.1.0)
- **language-service**: Typecheck templates which would require inline typecheck blocks ([#68454](https://github.com/angular/angular/pull/68454)) (22.1.0)
- **migrations**: add migration from injectable to service (22.1.0)
- **router**: handle null and undefined inputs in RouterLinkActive (22.1.0)
- **compiler**: allow template to access private props (22.2.0)
- **compiler-cli**: add strictUnclaimedEventNames option to catch misspelled output bindings (22.2.0)
- **compiler-cli**: scope type-checking of keyed defer blocks (22.2.0)
- **core**: add ErrorBoundary programmatic APIs ([#70463](https://github.com/angular/angular/pull/70463)) (22.2.0)
- **core**: add utility for testing directives (22.2.0)
- **core**: allow reading `Injector` from a view or content query (22.2.0)
- **core**: support annotations in WebMCP tool declarations (22.2.0)
- **forms**: allow permanent hidden fields in signal forms (22.2.0)
- **forms**: hard-code `readOnlyHint` and `untrustedContentHint` for WebMCP implicit signal forms (22.2.0)
- **language-service**: add support for `@boundary` blocks ([#70463](https://github.com/angular/angular/pull/70463)) (22.2.0)
- **router**: add containsTree as public API (22.2.0)
- **router**: allow throwing RedirectCommand to trigger redirects (22.2.0)
- **router**: expose router resources in public API (22.2.0)
- **router**: stabilize auto cleanup injectors feature (22.2.0)
- **migrations**: migrate static string and array ngClass bindings to class (22.2.4)
- **compiler**: report unknown property bindings on explicit ng-template elements (22.3.0)
- **compiler-cli**: add check for numeric CSS properties requiring units (22.3.0)
- **compiler-cli**: port preprocessor serve tool (22.3.0)
- **compiler-cli**: support synchronous WASM execution in preprocessor ([#71313](https://github.com/angular/angular/pull/71313)) (22.3.0)
- **core**: add `scrollMargin` to `@defer` viewport options (22.3.0)
- **core**: expose `debugging` annotation (22.3.0)
- **core**: support increment/decrement operators in expressions (22.3.0)
- **http**: add `HttpClient.query()` method for HTTP QUERY requests (22.3.0)
- **language-service**: add smart selection ranges for templates (22.3.0)
- **router**: add focusReset to NavigationBehaviorOptions (22.3.0)
- **router**: add navigate method to RouterTestingHarness (22.3.0)
- **router**: add scroll input to RouterLink (22.3.0)
- **router**: introduce route error boundaries and redirect handling (22.3.0)
- **router**: make route resources reactive and support parallel dependent loading (22.3.0)
- **router**: Mark view transitions as stable (22.3.0)
- **router**: support direct component param (22.3.0)
- **router**: update  RouterTestingHarness documentation (22.3.0)

### Features: cli 22.x

- **@angular/cli**: add support for Node.js 26.0.0 (22.0.0)
- **@schematics/angular**: add migrate-karma-to-vitest update migration (22.0.0)
- **@schematics/angular**: add migration to add istanbul-lib-instrument (22.0.0)
- **@schematics/angular**: conditionally install istanbul coverage provider for Vitest migration (22.0.0)
- **@schematics/angular**: migrate fake async to Vitest fake timers (22.0.0)
- **@schematics/angular**: migrate fakeAsync's flush behavior when used in beforeEach (22.0.0)
- **@schematics/angular**: rely on strict template default in generated workspaces (22.0.0)
- **@schematics/angular**: set up fake timers in beforeEach instead of beforeAll (22.0.0)
- **@schematics/angular**: stabilize refactor-jasmine-vitest schematic (22.0.0)
- **@schematics/angular**: update TSConfig globals during karma to vitest migration (22.0.0)
- **@angular/build**: add isolate option to unit-test builder (22.0.0)
- **@angular/build**: add process.env.PORT support to the dev server (22.0.0)
- **@angular/build**: add quiet option to suppress build noise in unit tests (22.0.0)
- **@angular/build**: enable chunk optimization by default with heuristics (22.0.0)
- **@angular/build**: move istanbul-lib-instrument to optional peer dependency (22.0.0)
- **@angular/build**: rename `experimentalPlatform` to `platform` in application builder (22.0.0)
- **@angular/build**: subresource integrity validation for dynamically loaded modules (22.0.0)
- **@angular/build**: support Istanbul coverage in Vitest runner (22.0.0)
- **@angular/build**: support runtime Zone.js detection in Vitest unit test runner (22.0.0)
- **@schematics/angular**: update ai-config to include Angular MCP server config (22.1.0)
- **@angular/build**: add built-in SQLite cache store fallback (22.1.0)
- **@angular/build**: emit debug ids for stable subresource integrity hashes (22.1.0)
- **@angular/build**: enable chunk optimization for server builds (22.1.0)
- **@angular/build**: migrate advanced optimization Babel plugins to oxc-parser + magic-string (22.1.0)
- **@angular/build**: migrate i18n inliner to oxc-parser + magic-string (22.1.0)
- **@angular/build**: share persistent build cache across git worktrees (22.1.0)
- **@angular/ssr**: support the standard Forwarded header (22.1.0)
- **@angular/cli**: add `--root` command line option to `mcp` command (22.2.0)
- **@angular/build**: migrate Angular Linker to oxc-parser and magic-string (22.2.0)
- **@angular/build**: Support splitting browser and server stats jsonfiles for easier consumption (22.2.0)
- **@schematics/angular**: add use-library-builder migration to migrate from ng-packagr (22.3.0)
- **@schematics/angular**: use library builder and add entry-point schematic (22.3.0)
- **@angular/cli**: support Oxfmt for automatic file formatting (22.3.0)
- **@angular/build**: add `prerender.format` option to prerender routes as `&lt;route&gt;.html` (22.3.0)
- **@angular/build**: add library builder (22.3.0)
- **@angular/build**: add polyfills option to unit-test builder (22.3.0)
