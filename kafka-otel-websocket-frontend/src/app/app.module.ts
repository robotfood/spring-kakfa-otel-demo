import { APP_INITIALIZER, NgModule } from '@angular/core';

@NgModule({
  providers: [
    {
      provide: APP_INITIALIZER,
      useFactory: faroInitializer,
      deps: [], // <-- Add your dependencies here
      multi: true,
    },
  ],
})
export class AppModule {}