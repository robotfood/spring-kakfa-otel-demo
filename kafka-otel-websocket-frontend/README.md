# MyAngularApp

## Browser monitoring and tracing (Grafana Faro)

The page has one form that publishes a message through the producer. `src/app/faro-initializer.ts` sends errors,
console output, web vitals, page views, sessions and traces to Grafana Alloy: logs go to Loki, traces go through
the OTel collector to Tempo.

```bash
mvn -f ../pom.xml clean package -DskipTests -Dimage.publish=false
(cd ../docker-compose && docker compose up -d --build producer consumer alloy grafana tempo loki)
npm start   # then open http://localhost:4200 and press Send
node scripts/trace-check.mjs   # optional: asserts one trace spans page, producer and consumer
```

In Grafana (http://localhost:3000): Explore → Tempo, `{resource.service.name="frontend"}`; Explore → Loki,
`{service_name="frontend"}`.

`npm start` proxies `/api` to the producer on `localhost:8090` (`proxy.conf.json`), so requests are same-origin and
carry a `traceparent` header. The collector address is the `faro-url` meta tag in `src/index.html`; the receiver only
accepts browsers on `http://localhost:4200` (`../docker-compose/alloy.config`).

## Development server

To start a local development server, run:

```bash
ng serve
```

Once the server is running, open your browser and navigate to `http://localhost:4200/`. The application will automatically reload whenever you modify any of the source files.

## Code scaffolding

Angular CLI includes powerful code scaffolding tools. To generate a new component, run:

```bash
ng generate component component-name
```

For a complete list of available schematics (such as `components`, `directives`, or `pipes`), run:

```bash
ng generate --help
```

## Building

To build the project run:

```bash
ng build
```

This will compile your project and store the build artifacts in the `dist/` directory. By default, the production build optimizes your application for performance and speed.

## Running unit tests

To execute unit tests with the [Karma](https://karma-runner.github.io) test runner, use the following command:

```bash
ng test
```

## Running end-to-end tests

For end-to-end (e2e) testing, run:

```bash
ng e2e
```

Angular CLI does not come with an end-to-end testing framework by default. You can choose one that suits your needs.

## Additional Resources

For more information on using the Angular CLI, including detailed command references, visit the [Angular CLI Overview and Command Reference](https://angular.dev/tools/cli) page.
