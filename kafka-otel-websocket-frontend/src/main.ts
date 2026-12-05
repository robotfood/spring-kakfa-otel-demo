import { bootstrapApplication } from '@angular/platform-browser';
import { appConfig } from './app/app.config';
import { AppComponent } from './app/app.component';
import { startFaro } from './app/faro-initializer';

// Start before Angular so that bootstrap errors are captured too.
startFaro();

bootstrapApplication(AppComponent, appConfig)
  .catch((err) => console.error(err));
