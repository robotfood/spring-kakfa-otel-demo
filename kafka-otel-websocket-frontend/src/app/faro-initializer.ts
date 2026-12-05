import { getWebInstrumentations, initializeFaro } from '@grafana/faro-web-sdk';
import { TracingInstrumentation } from '@grafana/faro-web-tracing';

/**
 * Browser monitoring: errors, console output, web vitals, page views, sessions and traces of fetch calls.
 * Same-origin requests carry a `traceparent` header, which the Java agent in the producer continues.
 * The collector address comes from <meta name="faro-url"> in index.html; without it Faro stays off.
 */
export function startFaro(): void {
  const url = document.querySelector<HTMLMetaElement>('meta[name="faro-url"]')?.content;
  if (!url) {
    return;
  }
  initializeFaro({
    url,
    app: { name: 'frontend', version: '1.0.0' },
    instrumentations: [...getWebInstrumentations(), new TracingInstrumentation()],
    // Capture every console level, including debug and log.
    consoleInstrumentation: { disabledLevels: [] },
  });
}
