import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { APP_INITIALIZER, ApplicationConfig, LOCALE_ID, provideZoneChangeDetection } from '@angular/core';
import { registerLocaleData } from '@angular/common';
import localeFr from '@angular/common/locales/fr';
import { provideRouter, withComponentInputBinding, withHashLocation } from '@angular/router';
import { environment } from '../environments/environment';
import { routes } from './app.routes';
import { RuntimeConfigService } from './core/config/runtime-config';
import { demoBackendInterceptor } from './core/demo/demo-backend.interceptor';
import { apiInterceptor } from './core/http/api.interceptor';

registerLocaleData(localeFr);

export const appConfig: ApplicationConfig = {
  providers: [
    provideZoneChangeDetection({ eventCoalescing: true }),
    // La démo est servie comme fichiers statiques sans réécriture d'URL : routage par #.
    provideRouter(routes, withComponentInputBinding(), ...(environment.demo ? [withHashLocation()] : [])),
    // L'ordre compte : la démo répond avant que l'URL de l'API ne soit préfixée.
    provideHttpClient(withInterceptors([demoBackendInterceptor, apiInterceptor])),
    { provide: LOCALE_ID, useValue: 'fr-FR' },
    {
      provide: APP_INITIALIZER,
      multi: true,
      deps: [RuntimeConfigService],
      useFactory: (config: RuntimeConfigService) => () => config.load(),
    },
  ],
};
