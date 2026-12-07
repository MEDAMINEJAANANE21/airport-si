import { Routes } from '@angular/router';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'trafic' },
  {
    path: 'trafic',
    title: 'Trafic',
    loadComponent: () => import('./features/trafic/trafic.component').then((m) => m.TraficComponent),
  },
  {
    path: 'vols',
    title: 'Vols',
    loadComponent: () => import('./features/vols/vols.component').then((m) => m.VolsComponent),
  },
  {
    path: 'avions',
    title: 'Flotte',
    loadComponent: () => import('./features/avions/avions.component').then((m) => m.AvionsComponent),
  },
  {
    path: 'hangars',
    title: 'Hangars',
    loadComponent: () => import('./features/hangars/hangars.component').then((m) => m.HangarsComponent),
  },
  {
    path: 'pistes',
    title: 'Pistes',
    loadComponent: () => import('./features/pistes/pistes.component').then((m) => m.PistesComponent),
  },
  { path: '**', redirectTo: 'trafic' },
];
