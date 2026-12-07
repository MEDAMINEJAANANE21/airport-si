import { ChangeDetectionStrategy, Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Observable } from 'rxjs';
import { AvionApi, PisteApi, VolApi } from '../../core/api/airport-api';
import { Avion, Page, Piste, StatutVol, UsagePiste, Vol } from '../../core/api/models';
import { formatHeure, fromInputValue, toInputValue } from '../../shared/format';
import { NoticeService } from '../../shared/notice.service';
import { StatusBadgeComponent, statusLabel } from '../../shared/status-badge.component';

const PAGE_SIZE = 10;

interface Transition {
  statut: StatutVol;
  label: string;
}

const TRANSITIONS: Record<StatutVol, Transition[]> = {
  PREVU: [
    { statut: 'EN_VOL', label: 'Décollage' },
    { statut: 'ANNULE', label: 'Annuler le vol' },
  ],
  EN_VOL: [{ statut: 'TERMINE', label: 'Atterrissage' }],
  TERMINE: [],
  ANNULE: [],
};

@Component({
  selector: 'app-vols',
  standalone: true,
  imports: [FormsModule, StatusBadgeComponent],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './vols.component.html',
})
export class VolsComponent implements OnInit {
  private readonly vols = inject(VolApi);
  private readonly avions = inject(AvionApi);
  private readonly pistes = inject(PisteApi);
  private readonly notices = inject(NoticeService);

  protected readonly statuts: StatutVol[] = ['PREVU', 'EN_VOL', 'TERMINE', 'ANNULE'];
  protected readonly filtre = signal<StatutVol | null>(null);
  protected readonly page = signal<Page<Vol> | null>(null);
  protected readonly selected = signal<Vol | null>(null);
  protected readonly avionsDisponibles = signal<Avion[]>([]);
  protected readonly pistesLibres = signal<Piste[]>([]);
  protected readonly showForm = signal(false);

  protected readonly pageCount = computed(() => {
    const p = this.page();
    return p ? Math.max(1, Math.ceil(p.totalElements / p.size)) : 1;
  });

  protected form = this.emptyForm();
  protected horaire = { heureDepart: '', heureArrivee: '' };
  protected pisteChoice: Record<UsagePiste, string> = { decollage: '', atterrissage: '' };

  protected readonly heure = formatHeure;
  protected readonly label = statusLabel;
  protected readonly transitions = (vol: Vol) => TRANSITIONS[vol.statut];
  protected readonly usages: { key: UsagePiste; label: string }[] = [
    { key: 'decollage', label: 'Décollage' },
    { key: 'atterrissage', label: 'Atterrissage' },
  ];

  protected pisteOf(vol: Vol, usage: UsagePiste): string | null {
    return usage === 'decollage' ? vol.pisteDecollageId : vol.pisteAtterrissageId;
  }

  ngOnInit(): void {
    this.load(0);
  }

  protected load(pageIndex = this.page()?.page ?? 0): void {
    this.vols.list(this.filtre(), pageIndex, PAGE_SIZE).subscribe({
      next: (page) => {
        this.page.set(page);
        const current = this.selected();
        this.selected.set(current ? (page.content.find((v) => v.id === current.id) ?? null) : null);
      },
      error: (e) => this.notices.error(e),
    });
  }

  protected setFiltre(statut: StatutVol | null): void {
    this.filtre.set(statut);
    this.load(0);
  }

  protected openForm(): void {
    this.form = this.emptyForm();
    this.showForm.set(true);
    this.avions.list('DISPONIBLE').subscribe({
      next: (avions) => this.avionsDisponibles.set(avions),
      error: (e) => this.notices.error(e),
    });
  }

  protected create(): void {
    const body = {
      ...this.form,
      heureDepart: fromInputValue(this.form.heureDepart),
      heureArrivee: fromInputValue(this.form.heureArrivee),
    };
    this.run(this.vols.create(body), (vol) => {
      this.showForm.set(false);
      return `Vol #${vol.id} ${vol.origine} → ${vol.destination} créé`;
    });
  }

  protected select(vol: Vol): void {
    if (this.selected()?.id === vol.id) {
      this.selected.set(null);
      return;
    }
    this.selected.set(vol);
    this.horaire = { heureDepart: toInputValue(vol.heureDepart), heureArrivee: toInputValue(vol.heureArrivee) };
    this.pisteChoice = { decollage: '', atterrissage: '' };
    this.pistes.list('LIBRE').subscribe({
      next: (pistes) => this.pistesLibres.set(pistes),
      error: (e) => this.notices.error(e),
    });
  }

  protected changeStatut(vol: Vol, transition: Transition): void {
    this.run(this.vols.changeStatut(vol.id, transition.statut), () => `Vol #${vol.id} : ${statusLabel(transition.statut)}`);
  }

  protected reschedule(vol: Vol): void {
    const { heureDepart, heureArrivee } = this.horaire;
    this.run(
      this.vols.reschedule(vol.id, fromInputValue(heureDepart), fromInputValue(heureArrivee)),
      () => `Horaires du vol #${vol.id} mis à jour`,
    );
  }

  protected assignPiste(vol: Vol, usage: UsagePiste): void {
    const pisteId = this.pisteChoice[usage];
    if (!pisteId) return;
    this.run(this.vols.assignPiste(vol.id, usage, pisteId), () => `Piste ${pisteId} affectée au vol #${vol.id}`);
  }

  protected releasePiste(vol: Vol, usage: UsagePiste): void {
    this.run(this.vols.releasePiste(vol.id, usage), () => `Piste libérée pour le vol #${vol.id}`);
  }

  protected remove(vol: Vol): void {
    this.run(this.vols.delete(vol.id), () => {
      this.selected.set(null);
      return `Vol #${vol.id} supprimé`;
    });
  }

  private run<T>(action: Observable<T>, success: (result: T) => string): void {
    action.subscribe({
      next: (result) => {
        this.notices.ok(success(result));
        this.load();
        if (this.selected()) this.pistes.list('LIBRE').subscribe((p) => this.pistesLibres.set(p));
      },
      error: (e) => this.notices.error(e),
    });
  }

  private emptyForm() {
    return { origine: 'GNB', destination: '', heureDepart: '', heureArrivee: '', avionImmatriculation: '' };
  }
}
