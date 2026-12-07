import { ChangeDetectionStrategy, Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Observable } from 'rxjs';
import { AvionApi, HangarApi } from '../../core/api/airport-api';
import { Avion, EtatAvion, Hangar } from '../../core/api/models';
import { NoticeService } from '../../shared/notice.service';
import { StatusBadgeComponent, statusLabel } from '../../shared/status-badge.component';

// EN_VOL n'est pas proposé : un avion décolle via son vol, pas via la fiche avion.
const ETATS_MANUELS: Record<EtatAvion, EtatAvion[]> = {
  DISPONIBLE: ['MAINTENANCE'],
  MAINTENANCE: ['DISPONIBLE'],
  EN_VOL: [],
};

@Component({
  selector: 'app-avions',
  standalone: true,
  imports: [FormsModule, StatusBadgeComponent],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './avions.component.html',
})
export class AvionsComponent implements OnInit {
  private readonly api = inject(AvionApi);
  private readonly hangarApi = inject(HangarApi);
  private readonly notices = inject(NoticeService);

  protected readonly etats: EtatAvion[] = ['DISPONIBLE', 'MAINTENANCE', 'EN_VOL'];
  protected readonly filtre = signal<EtatAvion | null>(null);
  protected readonly avions = signal<Avion[] | null>(null);
  protected readonly hangars = signal<Hangar[]>([]);
  protected readonly showForm = signal(false);
  protected readonly confirming = signal<string | null>(null);

  protected form = { immatriculation: '', type: '', capacite: 150 };
  protected readonly label = statusLabel;
  protected readonly etatsPossibles = (avion: Avion) => ETATS_MANUELS[avion.etat];

  ngOnInit(): void {
    this.load();
    this.hangarApi.list().subscribe({ next: (h) => this.hangars.set(h), error: () => this.hangars.set([]) });
  }

  protected load(): void {
    this.api.list(this.filtre()).subscribe({
      next: (avions) => this.avions.set(avions),
      error: (e) => this.notices.error(e),
    });
  }

  protected setFiltre(etat: EtatAvion | null): void {
    this.filtre.set(etat);
    this.load();
  }

  protected create(): void {
    this.run(this.api.create(this.form), (a) => {
      this.showForm.set(false);
      this.form = { immatriculation: '', type: '', capacite: 150 };
      return `${a.immatriculation} ajouté à la flotte`;
    });
  }

  protected changeEtat(avion: Avion, etat: EtatAvion): void {
    this.run(this.api.changeEtat(avion.immatriculation, etat), () => `${avion.immatriculation} : ${statusLabel(etat)}`);
  }

  protected moveTo(avion: Avion, hangarId: string): void {
    if (hangarId === '') {
      this.run(this.api.leaveHangar(avion.immatriculation), () => `${avion.immatriculation} sorti du hangar`);
    } else {
      this.run(this.api.parkIn(avion.immatriculation, hangarId), () => `${avion.immatriculation} rangé dans ${hangarId}`);
    }
  }

  protected remove(avion: Avion): void {
    this.confirming.set(null);
    this.run(this.api.delete(avion.immatriculation), () => `${avion.immatriculation} retiré de la flotte`);
  }

  private run<T>(action: Observable<T>, success: (result: T) => string): void {
    action.subscribe({
      next: (result) => {
        this.notices.ok(success(result));
        this.load();
        this.hangarApi.list().subscribe((h) => this.hangars.set(h));
      },
      error: (e) => {
        this.notices.error(e);
        this.load();
      },
    });
  }
}
