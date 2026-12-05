# MyAngularApp

## Browser monitoring (Grafana Faro)

`src/app/faro-initializer.ts` sends errors, console output, web vitals, page views and sessions to Grafana Alloy,
which stores them in Loki. To try it:

```bash
(cd ../docker-compose && docker compose up -d alloy loki grafana)
npm start   # then open http://localhost:4200
```

In Grafana (http://localhost:3000), Explore → Loki: `{service_name="frontend"}`.

The collector address is the `faro-url` meta tag in `src/index.html`. The receiver only accepts browsers on
`http://localhost:4200` (`../docker-compose/alloy.config`). Browser tracing is not set up.



This project was generated using [Angular CLI](https://github.com/angular/angular-cli) version 19.1.5 and upgraded to 22.3.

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
