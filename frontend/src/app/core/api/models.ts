export type EtatAvion = 'DISPONIBLE' | 'MAINTENANCE' | 'EN_VOL';
export type EtatHangar = 'DISPONIBLE' | 'PLEIN' | 'MAINTENANCE';
export type EtatPiste = 'LIBRE' | 'OCCUPEE' | 'MAINTENANCE';
export type StatutVol = 'PREVU' | 'EN_VOL' | 'TERMINE' | 'ANNULE';
export type UsagePiste = 'decollage' | 'atterrissage';

export interface Avion {
  immatriculation: string;
  type: string;
  capacite: number;
  etat: EtatAvion;
  hangarId: string | null;
}

export interface Hangar {
  identifier: string;
  capacite: number;
  etat: EtatHangar;
}

export interface Piste {
  identifier: string;
  longueur: number;
  etat: EtatPiste;
}

export interface Vol {
  id: number;
  origine: string;
  destination: string;
  heureDepart: string;
  heureArrivee: string;
  statut: StatutVol;
  avionImmatriculation: string;
  pisteDecollageId: string | null;
  pisteAtterrissageId: string | null;
}

export interface NouvelAvion {
  immatriculation: string;
  type: string;
  capacite: number;
}

export interface NouveauHangar {
  identifier: string;
  capacite: number;
}

export interface NouvellePiste {
  identifier: string;
  longueur: number;
}

export interface NouveauVol {
  origine: string;
  destination: string;
  heureDepart: string;
  heureArrivee: string;
  avionImmatriculation: string;
}

export interface Page<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
}

export interface Trafic {
  volsParStatut: Record<StatutVol, number>;
  departs: Vol[];
  arrivees: Vol[];
  pistesParEtat: Record<EtatPiste, string[]>;
}
