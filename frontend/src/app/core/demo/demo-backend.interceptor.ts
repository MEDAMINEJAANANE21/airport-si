import { HttpErrorResponse, HttpInterceptorFn, HttpRequest, HttpResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { delay, of, throwError } from 'rxjs';
import { RuntimeConfigService } from '../config/runtime-config';
import { DemoError, DemoStore } from './demo-store';

type Handler = (match: string[], req: HttpRequest<any>) => unknown;

interface Route {
  method: string;
  pattern: RegExp;
  handle: Handler;
}

const store = new DemoStore();
const param = (req: HttpRequest<unknown>, name: string) => req.params.get(name);
const id = (value: string) => Number(value);

// Mêmes URL que l'API Spring : les composants ne savent pas qu'ils parlent à la démo.
const routes: Route[] = [
  { method: 'GET', pattern: /^\/api\/avions$/, handle: (_, r) => store.listAvions(param(r, 'etat')) },
  { method: 'POST', pattern: /^\/api\/avions$/, handle: (_, r) => store.createAvion(r.body) },
  { method: 'PATCH', pattern: /^\/api\/avions\/([^/]+)\/etat$/, handle: ([a], r) => store.changeEtatAvion(a, r.body.etat) },
  { method: 'PUT', pattern: /^\/api\/avions\/([^/]+)\/hangar\/([^/]+)$/, handle: ([a, h]) => store.parkIn(a, h) },
  { method: 'DELETE', pattern: /^\/api\/avions\/([^/]+)\/hangar$/, handle: ([a]) => store.leaveHangar(a) },
  { method: 'DELETE', pattern: /^\/api\/avions\/([^/]+)$/, handle: ([a]) => store.deleteAvion(a) },

  { method: 'GET', pattern: /^\/api\/hangars$/, handle: (_, r) => store.listHangars(param(r, 'etat')) },
  { method: 'GET', pattern: /^\/api\/hangars\/([^/]+)\/avions$/, handle: ([h]) => store.avionsIn(h) },
  { method: 'POST', pattern: /^\/api\/hangars$/, handle: (_, r) => store.createHangar(r.body) },
  { method: 'PATCH', pattern: /^\/api\/hangars\/([^/]+)\/etat$/, handle: ([h], r) => store.changeEtatHangar(h, r.body.etat) },
  { method: 'DELETE', pattern: /^\/api\/hangars\/([^/]+)$/, handle: ([h]) => store.deleteHangar(h) },

  { method: 'GET', pattern: /^\/api\/pistes$/, handle: (_, r) => store.listPistes(param(r, 'etat')) },
  { method: 'POST', pattern: /^\/api\/pistes$/, handle: (_, r) => store.createPiste(r.body) },
  { method: 'PATCH', pattern: /^\/api\/pistes\/([^/]+)\/etat$/, handle: ([p], r) => store.changeEtatPiste(p, r.body.etat) },
  { method: 'DELETE', pattern: /^\/api\/pistes\/([^/]+)$/, handle: ([p]) => store.deletePiste(p) },

  {
    method: 'GET',
    pattern: /^\/api\/vols$/,
    handle: (_, r) => store.listVols(param(r, 'statut'), Number(param(r, 'page') ?? 0), Number(param(r, 'size') ?? 20)),
  },
  { method: 'POST', pattern: /^\/api\/vols$/, handle: (_, r) => store.createVol(r.body) },
  {
    method: 'PATCH',
    pattern: /^\/api\/vols\/(\d+)\/horaire$/,
    handle: ([v], r) => store.reschedule(id(v), r.body.heureDepart, r.body.heureArrivee),
  },
  { method: 'PATCH', pattern: /^\/api\/vols\/(\d+)\/statut$/, handle: ([v], r) => store.changeStatut(id(v), r.body.etat) },
  {
    method: 'PUT',
    pattern: /^\/api\/vols\/(\d+)\/pistes\/(decollage|atterrissage)\/([^/]+)$/,
    handle: ([v, usage, p]) => store.assignPiste(id(v), usage as 'decollage', p),
  },
  {
    method: 'DELETE',
    pattern: /^\/api\/vols\/(\d+)\/pistes\/(decollage|atterrissage)$/,
    handle: ([v, usage]) => store.releasePiste(id(v), usage as 'decollage'),
  },
  { method: 'DELETE', pattern: /^\/api\/vols\/(\d+)$/, handle: ([v]) => store.deleteVol(id(v)) },

  {
    method: 'GET',
    pattern: /^\/api\/planning\/pistes\/([^/]+)$/,
    handle: ([p], r) => store.planning(p, param(r, 'debut'), param(r, 'fin')),
  },
  {
    method: 'GET',
    pattern: /^\/api\/planning\/pistes-disponibles$/,
    handle: (_, r) => store.availablePistes(param(r, 'debut') ?? '', param(r, 'fin') ?? ''),
  },
  { method: 'GET', pattern: /^\/api\/trafic$/, handle: () => store.trafic() },
];

export const demoBackendInterceptor: HttpInterceptorFn = (req, next) => {
  if (!inject(RuntimeConfigService).config.features.demoMode || !req.url.startsWith('/api/')) {
    return next(req);
  }

  for (const route of routes) {
    const match = route.method === req.method ? route.pattern.exec(req.url) : null;
    if (!match) continue;

    try {
      const groups = match.slice(1).map(decodeURIComponent);
      const body = route.handle(groups, req) ?? null;
      const status = req.method === 'POST' ? 201 : body === null ? 204 : 200;
      return of(new HttpResponse({ status, body, url: req.url })).pipe(delay(120));
    } catch (error) {
      if (error instanceof DemoError) {
        return throwError(() => new HttpErrorResponse({ status: error.status, error: { detail: error.message }, url: req.url }));
      }
      throw error;
    }
  }
  return throwError(() => new HttpErrorResponse({ status: 404, error: { detail: `Route inconnue : ${req.method} ${req.url}` } }));
};
