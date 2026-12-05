import { getWebInstrumentations, initializeFaro } from '@grafana/faro-web-sdk';

/**
 * Browser monitoring: errors, console output, web vitals, page views and sessions.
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
    instrumentations: getWebInstrumentations(),
    // Capture every console level, including debug and log.
    consoleInstrumentation: { disabledLevels: [] },
  });
}
