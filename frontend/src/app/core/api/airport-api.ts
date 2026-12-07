import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import {
  Avion,
  EtatAvion,
  EtatHangar,
  EtatPiste,
  Hangar,
  NouveauHangar,
  NouveauVol,
  NouvelAvion,
  NouvellePiste,
  Page,
  Piste,
  StatutVol,
  Trafic,
  UsagePiste,
  Vol,
} from './models';

function filter(name: string, value: string | null | undefined): HttpParams {
  return value ? new HttpParams().set(name, value) : new HttpParams();
}

@Injectable({ providedIn: 'root' })
export class AvionApi {
  private readonly http = inject(HttpClient);
  private readonly url = '/api/avions';

  list(etat?: EtatAvion | null): Observable<Avion[]> {
    return this.http.get<Avion[]>(this.url, { params: filter('etat', etat) });
  }

  create(avion: NouvelAvion): Observable<Avion> {
    return this.http.post<Avion>(this.url, avion);
  }

  changeEtat(immatriculation: string, etat: EtatAvion): Observable<Avion> {
    return this.http.patch<Avion>(`${this.url}/${encodeURIComponent(immatriculation)}/etat`, { etat });
  }

  parkIn(immatriculation: string, hangarId: string): Observable<Avion> {
    return this.http.put<Avion>(
      `${this.url}/${encodeURIComponent(immatriculation)}/hangar/${encodeURIComponent(hangarId)}`,
      null,
    );
  }

  leaveHangar(immatriculation: string): Observable<Avion> {
    return this.http.delete<Avion>(`${this.url}/${encodeURIComponent(immatriculation)}/hangar`);
  }

  delete(immatriculation: string): Observable<void> {
    return this.http.delete<void>(`${this.url}/${encodeURIComponent(immatriculation)}`);
  }
}

@Injectable({ providedIn: 'root' })
export class HangarApi {
  private readonly http = inject(HttpClient);
  private readonly url = '/api/hangars';

  list(etat?: EtatHangar | null): Observable<Hangar[]> {
    return this.http.get<Hangar[]>(this.url, { params: filter('etat', etat) });
  }

  avions(identifier: string): Observable<Avion[]> {
    return this.http.get<Avion[]>(`${this.url}/${encodeURIComponent(identifier)}/avions`);
  }

  create(hangar: NouveauHangar): Observable<Hangar> {
    return this.http.post<Hangar>(this.url, hangar);
  }

  changeEtat(identifier: string, etat: EtatHangar): Observable<Hangar> {
    return this.http.patch<Hangar>(`${this.url}/${encodeURIComponent(identifier)}/etat`, { etat });
  }

  delete(identifier: string): Observable<void> {
    return this.http.delete<void>(`${this.url}/${encodeURIComponent(identifier)}`);
  }
}

@Injectable({ providedIn: 'root' })
export class PisteApi {
  private readonly http = inject(HttpClient);
  private readonly url = '/api/pistes';

  list(etat?: EtatPiste | null): Observable<Piste[]> {
    return this.http.get<Piste[]>(this.url, { params: filter('etat', etat) });
  }

  create(piste: NouvellePiste): Observable<Piste> {
    return this.http.post<Piste>(this.url, piste);
  }

  changeEtat(identifier: string, etat: EtatPiste): Observable<Piste> {
    return this.http.patch<Piste>(`${this.url}/${encodeURIComponent(identifier)}/etat`, { etat });
  }

  delete(identifier: string): Observable<void> {
    return this.http.delete<void>(`${this.url}/${encodeURIComponent(identifier)}`);
  }
}

@Injectable({ providedIn: 'root' })
export class VolApi {
  private readonly http = inject(HttpClient);
  private readonly url = '/api/vols';

  list(statut: StatutVol | null, page = 0, size = 20): Observable<Page<Vol>> {
    const params = filter('statut', statut).set('page', page).set('size', size);
    return this.http.get<Page<Vol>>(this.url, { params });
  }

  create(vol: NouveauVol): Observable<Vol> {
    return this.http.post<Vol>(this.url, vol);
  }

  reschedule(id: number, heureDepart: string, heureArrivee: string): Observable<Vol> {
    return this.http.patch<Vol>(`${this.url}/${id}/horaire`, { heureDepart, heureArrivee });
  }

  changeStatut(id: number, statut: StatutVol): Observable<Vol> {
    return this.http.patch<Vol>(`${this.url}/${id}/statut`, { etat: statut });
  }

  assignPiste(id: number, usage: UsagePiste, pisteId: string): Observable<Vol> {
    return this.http.put<Vol>(`${this.url}/${id}/pistes/${usage}/${encodeURIComponent(pisteId)}`, null);
  }

  releasePiste(id: number, usage: UsagePiste): Observable<Vol> {
    return this.http.delete<Vol>(`${this.url}/${id}/pistes/${usage}`);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}

@Injectable({ providedIn: 'root' })
export class PlanningApi {
  private readonly http = inject(HttpClient);
  private readonly url = '/api/planning';

  planning(pisteId: string, debut?: string, fin?: string): Observable<Vol[]> {
    let params = new HttpParams();
    if (debut && fin) {
      params = params.set('debut', debut).set('fin', fin);
    }
    return this.http.get<Vol[]>(`${this.url}/pistes/${encodeURIComponent(pisteId)}`, { params });
  }

  availablePistes(debut: string, fin: string): Observable<string[]> {
    return this.http.get<string[]>(`${this.url}/pistes-disponibles`, { params: { debut, fin } });
  }
}

@Injectable({ providedIn: 'root' })
export class TraficApi {
  private readonly http = inject(HttpClient);

  dashboard(): Observable<Trafic> {
    return this.http.get<Trafic>('/api/trafic');
  }
}
