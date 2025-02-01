import { initializeFaro, getWebInstrumentations } from '@grafana/faro-web-sdk';

export function faroInitializer(): Function {
  return async () => {
    initializeFaro({
      url: 'https://collector-host:12345/collect',
      apiKey: 'secret',
      app: {
        name: 'frontend',
        version: '1.0.0',
      },
      instrumentations: [...getWebInstrumentations({ captureConsole: true, captureConsoleDisabledLevels: [] })],
    });
  };
}
