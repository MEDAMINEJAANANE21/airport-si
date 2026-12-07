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
} from '../api/models';

export class DemoError extends Error {
  constructor(
    readonly status: 400 | 404 | 409,
    message: string,
  ) {
    super(message);
  }
}

const TRANSITIONS_AVION: Record<EtatAvion, EtatAvion[]> = {
  DISPONIBLE: ['MAINTENANCE', 'EN_VOL'],
  MAINTENANCE: ['DISPONIBLE'],
  EN_VOL: ['DISPONIBLE'],
};

const TRANSITIONS_VOL: Record<StatutVol, StatutVol[]> = {
  PREVU: ['EN_VOL', 'ANNULE'],
  EN_VOL: ['TERMINE'],
  TERMINE: [],
  ANNULE: [],
};

const ACTIFS: StatutVol[] = ['PREVU', 'EN_VOL'];
const SEPARATION_MS = 15 * 60_000;

function checkTransition<E extends string>(ressource: string, from: E, to: E, allowed: E[]): void {
  if (from !== to && !allowed.includes(to)) {
    throw new DemoError(409, `${ressource} : passage de ${from} à ${to} interdit`);
  }
}

function at(hour: number, minute: number, dayOffset = 0): string {
  const date = new Date();
  date.setDate(date.getDate() + dayOffset);
  date.setHours(hour, minute, 0, 0);
  const pad = (n: number) => String(n).padStart(2, '0');
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}T${pad(hour)}:${pad(minute)}:00`;
}

/**
 * Copie en mémoire des règles métier de l'API, utilisée par la démo publique
 * qui tourne sans backend. Les tests Kotlin restent la référence.
 */
export class DemoStore {
  private hangars = new Map<string, Hangar>();
  private avions = new Map<string, Avion>();
  private pistes = new Map<string, Piste>();
  private vols = new Map<number, Vol>();
  private sequence = 0;

  constructor() {
    this.seed();
  }

  // ---- Avions

  listAvions(etat?: string | null): Avion[] {
    return this.sorted(this.avions, (a) => a.immatriculation).filter((a) => !etat || a.etat === etat);
  }

  createAvion(input: NouvelAvion): Avion {
    const immatriculation = input.immatriculation?.trim().toUpperCase();
    if (!immatriculation || !input.type?.trim() || !(input.capacite > 0)) {
      throw new DemoError(400, 'Immatriculation, type et capacité positive sont obligatoires');
    }
    if (this.avions.has(immatriculation)) {
      throw new DemoError(409, `Avion ${immatriculation} existe déjà`);
    }
    const avion: Avion = { immatriculation, type: input.type.trim(), capacite: input.capacite, etat: 'DISPONIBLE', hangarId: null };
    this.avions.set(immatriculation, avion);
    return avion;
  }

  changeEtatAvion(id: string, etat: EtatAvion): Avion {
    const avion = this.avion(id);
    checkTransition('Avion', avion.etat, etat, TRANSITIONS_AVION[avion.etat]);
    return this.saveAvion({ ...avion, etat });
  }

  parkIn(id: string, hangarId: string): Avion {
    const avion = this.avion(id);
    if (avion.hangarId === hangarId) return avion;
    const hangar = this.hangar(hangarId);
    if (avion.etat === 'EN_VOL') throw new DemoError(409, `L'avion ${id} est en vol, il ne peut pas rentrer au hangar`);
    if (hangar.etat === 'MAINTENANCE') throw new DemoError(409, `Le hangar ${hangarId} est en maintenance`);
    const occupation = this.occupation(hangarId);
    if (occupation >= hangar.capacite) throw new DemoError(409, `Le hangar ${hangarId} est plein (${occupation}/${hangar.capacite})`);

    const previous = avion.hangarId;
    const saved = this.saveAvion({ ...avion, hangarId });
    if (previous) this.refreshHangar(previous);
    this.refreshHangar(hangarId);
    return saved;
  }

  leaveHangar(id: string): Avion {
    const avion = this.avion(id);
    if (!avion.hangarId) return avion;
    const saved = this.saveAvion({ ...avion, hangarId: null });
    this.refreshHangar(avion.hangarId);
    return saved;
  }

  deleteAvion(id: string): void {
    const avion = this.avion(id);
    if (avion.etat === 'EN_VOL') throw new DemoError(409, `L'avion ${id} est en vol, suppression impossible`);
    if ([...this.vols.values()].some((v) => v.avionImmatriculation === id)) {
      throw new DemoError(409, `L'avion ${id} a des vols enregistrés, suppression impossible`);
    }
    this.avions.delete(id);
    if (avion.hangarId) this.refreshHangar(avion.hangarId);
  }

  // ---- Hangars

  listHangars(etat?: string | null): Hangar[] {
    return this.sorted(this.hangars, (h) => h.identifier).filter((h) => !etat || h.etat === etat);
  }

  avionsIn(id: string): Avion[] {
    this.hangar(id);
    return this.listAvions().filter((a) => a.hangarId === id);
  }

  createHangar(input: NouveauHangar): Hangar {
    const identifier = input.identifier?.trim().toUpperCase();
    if (!identifier || !(input.capacite > 0)) throw new DemoError(400, 'Identifiant et capacité positive sont obligatoires');
    if (this.hangars.has(identifier)) throw new DemoError(409, `Hangar ${identifier} existe déjà`);
    const hangar: Hangar = { identifier, capacite: input.capacite, etat: 'DISPONIBLE' };
    this.hangars.set(identifier, hangar);
    return hangar;
  }

  changeEtatHangar(id: string, etat: EtatHangar): Hangar {
    const hangar = this.hangar(id);
    const occupation = this.occupation(id);
    if (etat === 'PLEIN' && hangar.etat !== 'PLEIN') throw new DemoError(409, `Hangar : passage de ${hangar.etat} à PLEIN interdit`);
    if (etat === 'MAINTENANCE' && occupation > 0) throw new DemoError(409, `Le hangar ${id} contient encore ${occupation} avion(s)`);
    if (etat === 'DISPONIBLE' && occupation >= hangar.capacite) throw new DemoError(409, `Le hangar ${id} est encore plein`);
    const updated = { ...hangar, etat };
    this.hangars.set(id, updated);
    return updated;
  }

  deleteHangar(id: string): void {
    this.hangar(id);
    const occupation = this.occupation(id);
    if (occupation > 0) throw new DemoError(409, `Le hangar ${id} contient encore ${occupation} avion(s)`);
    this.hangars.delete(id);
  }

  // ---- Pistes

  listPistes(etat?: string | null): Piste[] {
    return this.sorted(this.pistes, (p) => p.identifier).filter((p) => !etat || p.etat === etat);
  }

  createPiste(input: NouvellePiste): Piste {
    const identifier = input.identifier?.trim().toUpperCase();
    if (!identifier || !(input.longueur > 0)) throw new DemoError(400, 'Identifiant et longueur positive sont obligatoires');
    if (this.pistes.has(identifier)) throw new DemoError(409, `Piste ${identifier} existe déjà`);
    const piste: Piste = { identifier, longueur: input.longueur, etat: 'LIBRE' };
    this.pistes.set(identifier, piste);
    return piste;
  }

  changeEtatPiste(id: string, etat: EtatPiste): Piste {
    const piste = this.piste(id);
    if (etat === 'OCCUPEE' && piste.etat !== 'OCCUPEE') throw new DemoError(409, `Piste : passage de ${piste.etat} à OCCUPEE interdit`);
    if (etat !== piste.etat && this.activeOnPiste(id).length > 0) {
      throw new DemoError(409, `La piste ${id} est affectée à des vols actifs`);
    }
    const allowed: EtatPiste[] = piste.etat === 'LIBRE' ? ['OCCUPEE', 'MAINTENANCE'] : ['LIBRE'];
    checkTransition('Piste', piste.etat, etat, allowed);
    const updated = { ...piste, etat };
    this.pistes.set(id, updated);
    return updated;
  }

  deletePiste(id: string): void {
    this.piste(id);
    if (this.activeOnPiste(id).length > 0) throw new DemoError(409, `La piste ${id} est affectée à des vols actifs`);
    this.pistes.delete(id);
  }

  // ---- Vols

  listVols(statut: string | null, page: number, size: number): Page<Vol> {
    const all = [...this.vols.values()]
      .filter((v) => !statut || v.statut === statut)
      .sort((a, b) => a.heureDepart.localeCompare(b.heureDepart) || a.id - b.id);
    return { content: all.slice(page * size, page * size + size), page, size, totalElements: all.length };
  }

  createVol(input: NouveauVol): Vol {
    const origine = input.origine?.trim().toUpperCase();
    const destination = input.destination?.trim().toUpperCase();
    if (!origine || !destination) throw new DemoError(400, "L'origine et la destination sont obligatoires");
    if (origine === destination) throw new DemoError(400, "L'origine et la destination doivent être différentes");
    this.checkHoraire(input.heureDepart, input.heureArrivee);
    const avion = this.avion(input.avionImmatriculation);
    if (avion.etat !== 'DISPONIBLE') {
      throw new DemoError(409, `L'avion ${avion.immatriculation} n'est pas disponible (${avion.etat})`);
    }
    const vol: Vol = {
      id: ++this.sequence,
      origine,
      destination,
      heureDepart: input.heureDepart,
      heureArrivee: input.heureArrivee,
      statut: 'PREVU',
      avionImmatriculation: avion.immatriculation,
      pisteDecollageId: null,
      pisteAtterrissageId: null,
    };
    this.vols.set(vol.id, vol);
    return vol;
  }

  reschedule(id: number, heureDepart: string, heureArrivee: string): Vol {
    const vol = this.vol(id);
    this.checkEditable(vol);
    this.checkHoraire(heureDepart, heureArrivee);
    return this.saveVol({ ...vol, heureDepart, heureArrivee });
  }

  changeStatut(id: number, statut: StatutVol): Vol {
    const vol = this.vol(id);
    checkTransition('Vol', vol.statut, statut, TRANSITIONS_VOL[vol.statut]);
    if (statut === vol.statut) return vol;

    if (statut === 'EN_VOL') {
      const avion = this.avion(vol.avionImmatriculation);
      if (avion.etat !== 'DISPONIBLE') throw new DemoError(409, `L'avion ${avion.immatriculation} n'est pas disponible (${avion.etat})`);
      const saved = this.saveVol({ ...vol, statut });
      this.saveAvion({ ...avion, etat: 'EN_VOL', hangarId: null });
      if (avion.hangarId) this.refreshHangar(avion.hangarId);
      return saved;
    }

    const saved = this.saveVol({ ...vol, statut });
    if (statut === 'TERMINE') {
      const avion = this.avions.get(vol.avionImmatriculation);
      if (avion) this.saveAvion({ ...avion, etat: 'DISPONIBLE' });
    }
    this.releaseIfUnused(vol.pisteDecollageId);
    this.releaseIfUnused(vol.pisteAtterrissageId);
    return saved;
  }

  assignPiste(id: number, usage: UsagePiste, pisteId: string): Vol {
    const vol = this.vol(id);
    const piste = this.piste(pisteId);
    const field = usage === 'decollage' ? 'pisteDecollageId' : 'pisteAtterrissageId';
    if (vol[field] === pisteId) return vol;
    this.checkEditable(vol);
    if (piste.etat !== 'LIBRE') throw new DemoError(409, `La piste ${pisteId} n'est pas libre (${piste.etat})`);

    const previous = vol[field];
    const saved = this.saveVol({ ...vol, [field]: pisteId });
    this.pistes.set(pisteId, { ...piste, etat: 'OCCUPEE' });
    this.releaseIfUnused(previous);
    return saved;
  }

  releasePiste(id: number, usage: UsagePiste): Vol {
    const vol = this.vol(id);
    const field = usage === 'decollage' ? 'pisteDecollageId' : 'pisteAtterrissageId';
    const pisteId = vol[field];
    if (!pisteId) return vol;
    const saved = this.saveVol({ ...vol, [field]: null });
    this.releaseIfUnused(pisteId);
    return saved;
  }

  deleteVol(id: number): void {
    const vol = this.vol(id);
    if (vol.statut !== 'ANNULE') throw new DemoError(409, `Seul un vol ANNULE peut être supprimé (vol ${id} : ${vol.statut})`);
    this.vols.delete(id);
  }

  // ---- Planning et trafic

  planning(pisteId: string, debut?: string | null, fin?: string | null): Vol[] {
    this.piste(pisteId);
    const actifs = this.activeOnPiste(pisteId);
    if (!debut || !fin) return actifs;
    return actifs.filter((v) => this.overlaps(v, debut, fin));
  }

  availablePistes(debut: string, fin: string): string[] {
    if (!(debut < fin)) throw new DemoError(400, 'Le début de la période doit précéder la fin');
    return this.listPistes()
      .filter((p) => p.etat === 'LIBRE' && !this.activeOnPiste(p.identifier).some((v) => this.overlaps(v, debut, fin)))
      .map((p) => p.identifier);
  }

  trafic(): Trafic {
    const vols = [...this.vols.values()];
    const count = (s: StatutVol) => vols.filter((v) => v.statut === s).length;
    const actifs = vols.filter((v) => ACTIFS.includes(v.statut));
    const pistes = (e: EtatPiste) => this.listPistes(e).map((p) => p.identifier);
    return {
      volsParStatut: { PREVU: count('PREVU'), EN_VOL: count('EN_VOL'), TERMINE: count('TERMINE'), ANNULE: count('ANNULE') },
      departs: actifs.filter((v) => v.pisteDecollageId).sort((a, b) => a.heureDepart.localeCompare(b.heureDepart)),
      arrivees: actifs.filter((v) => v.pisteAtterrissageId).sort((a, b) => a.heureArrivee.localeCompare(b.heureArrivee)),
      pistesParEtat: { LIBRE: pistes('LIBRE'), OCCUPEE: pistes('OCCUPEE'), MAINTENANCE: pistes('MAINTENANCE') },
    };
  }

  // ---- Interne

  private seed(): void {
    [
      { identifier: 'H1', capacite: 3, etat: 'DISPONIBLE' },
      { identifier: 'H2', capacite: 2, etat: 'DISPONIBLE' },
      { identifier: 'H3', capacite: 4, etat: 'MAINTENANCE' },
    ].forEach((h) => this.hangars.set(h.identifier, h as Hangar));

    [
      { identifier: '09L', longueur: 3200, etat: 'OCCUPEE' },
      { identifier: '27R', longueur: 2700, etat: 'OCCUPEE' },
      { identifier: '14', longueur: 1800, etat: 'LIBRE' },
      { identifier: '32', longueur: 1800, etat: 'MAINTENANCE' },
    ].forEach((p) => this.pistes.set(p.identifier, p as Piste));

    [
      { immatriculation: 'F-GKXA', type: 'Airbus A320', capacite: 180, etat: 'DISPONIBLE', hangarId: 'H1' },
      { immatriculation: 'F-HBNC', type: 'Airbus A321neo', capacite: 220, etat: 'DISPONIBLE', hangarId: null },
      { immatriculation: 'F-GSPZ', type: 'Boeing 777-200', capacite: 312, etat: 'EN_VOL', hangarId: null },
      { immatriculation: 'F-HPJE', type: 'ATR 72-600', capacite: 70, etat: 'MAINTENANCE', hangarId: 'H2' },
      { immatriculation: 'F-GRHZ', type: 'Embraer E190', capacite: 100, etat: 'DISPONIBLE', hangarId: 'H1' },
    ].forEach((a) => this.avions.set(a.immatriculation, a as Avion));

    const vols: Omit<Vol, 'id'>[] = [
      { origine: 'GNB', destination: 'CDG', heureDepart: at(7, 10), heureArrivee: at(8, 20), statut: 'PREVU', avionImmatriculation: 'F-GKXA', pisteDecollageId: '09L', pisteAtterrissageId: null },
      { origine: 'GNB', destination: 'BCN', heureDepart: at(9, 45), heureArrivee: at(11, 15), statut: 'PREVU', avionImmatriculation: 'F-HBNC', pisteDecollageId: null, pisteAtterrissageId: null },
      { origine: 'JFK', destination: 'GNB', heureDepart: at(5, 30), heureArrivee: at(13, 40), statut: 'EN_VOL', avionImmatriculation: 'F-GSPZ', pisteDecollageId: null, pisteAtterrissageId: '27R' },
      { origine: 'GNB', destination: 'NCE', heureDepart: at(18, 0, -1), heureArrivee: at(19, 5, -1), statut: 'TERMINE', avionImmatriculation: 'F-GRHZ', pisteDecollageId: null, pisteAtterrissageId: null },
      { origine: 'GNB', destination: 'AJA', heureDepart: at(16, 20), heureArrivee: at(17, 30), statut: 'ANNULE', avionImmatriculation: 'F-GRHZ', pisteDecollageId: null, pisteAtterrissageId: null },
    ];
    vols.forEach((v) => {
      const id = ++this.sequence;
      this.vols.set(id, { ...v, id });
    });
  }

  private sorted<T>(map: Map<unknown, T>, key: (item: T) => string): T[] {
    return [...map.values()].sort((a, b) => key(a).localeCompare(key(b)));
  }

  private avion(id: string): Avion {
    return this.found(this.avions.get(id), 'Avion', id);
  }

  private hangar(id: string): Hangar {
    return this.found(this.hangars.get(id), 'Hangar', id);
  }

  private piste(id: string): Piste {
    return this.found(this.pistes.get(id), 'Piste', id);
  }

  private vol(id: number): Vol {
    return this.found(this.vols.get(id), 'Vol', id);
  }

  private found<T>(item: T | undefined, ressource: string, id: unknown): T {
    if (!item) throw new DemoError(404, `${ressource} ${id} introuvable`);
    return item;
  }

  private saveAvion(avion: Avion): Avion {
    this.avions.set(avion.immatriculation, avion);
    return avion;
  }

  private saveVol(vol: Vol): Vol {
    this.vols.set(vol.id, vol);
    return vol;
  }

  private occupation(hangarId: string): number {
    return [...this.avions.values()].filter((a) => a.hangarId === hangarId).length;
  }

  private refreshHangar(hangarId: string): void {
    const hangar = this.hangars.get(hangarId);
    if (!hangar || hangar.etat === 'MAINTENANCE') return;
    const etat: EtatHangar = this.occupation(hangarId) >= hangar.capacite ? 'PLEIN' : 'DISPONIBLE';
    this.hangars.set(hangarId, { ...hangar, etat });
  }

  private activeOnPiste(pisteId: string): Vol[] {
    return [...this.vols.values()]
      .filter((v) => ACTIFS.includes(v.statut) && (v.pisteDecollageId === pisteId || v.pisteAtterrissageId === pisteId))
      .sort((a, b) => a.heureDepart.localeCompare(b.heureDepart));
  }

  private releaseIfUnused(pisteId: string | null): void {
    if (!pisteId || this.activeOnPiste(pisteId).length > 0) return;
    const piste = this.pistes.get(pisteId);
    if (piste?.etat === 'OCCUPEE') this.pistes.set(pisteId, { ...piste, etat: 'LIBRE' });
  }

  private overlaps(vol: Vol, debut: string, fin: string): boolean {
    const start = new Date(vol.heureDepart).getTime() - SEPARATION_MS;
    const end = new Date(vol.heureArrivee).getTime() + SEPARATION_MS;
    return start < new Date(fin).getTime() && end > new Date(debut).getTime();
  }

  private checkHoraire(depart: string, arrivee: string): void {
    if (!depart || !arrivee || !(new Date(depart) < new Date(arrivee))) {
      throw new DemoError(400, "L'heure de départ doit précéder l'heure d'arrivée");
    }
  }

  private checkEditable(vol: Vol): void {
    if (vol.statut !== 'PREVU') throw new DemoError(409, `Le vol ${vol.id} est ${vol.statut}, il n'est plus modifiable`);
  }
}
