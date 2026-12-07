import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { TimeoutError, catchError, throwError, timeout } from 'rxjs';
import { RuntimeConfigService } from '../config/runtime-config';

export const apiInterceptor: HttpInterceptorFn = (req, next) => {
  if (!req.url.startsWith('/api/')) {
    return next(req);
  }
  const { apiBaseUrl, timeoutMs } = inject(RuntimeConfigService).config;

  return next(req.clone({ url: apiBaseUrl + req.url })).pipe(
    timeout(timeoutMs),
    catchError((error: unknown) => {
      if (error instanceof TimeoutError) {
        return throwError(
          () => new HttpErrorResponse({ status: 0, error: { detail: `Pas de réponse de l'API après ${timeoutMs / 1000} s` } }),
        );
      }
      return throwError(() => error);
    }),
  );
};

export function errorMessage(error: unknown): string {
  if (error instanceof HttpErrorResponse) {
    if (typeof error.error?.detail === 'string') {
      return error.error.detail;
    }
    if (error.status === 0) {
      return "L'API ne répond pas. Vérifiez qu'elle est démarrée et que l'URL de config.json est correcte.";
    }
    return `Erreur ${error.status}`;
  }
  return 'Erreur inattendue';
}
