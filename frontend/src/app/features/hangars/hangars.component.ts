import { ChangeDetectionStrategy, Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Observable, forkJoin } from 'rxjs';
import { AvionApi, HangarApi } from '../../core/api/airport-api';
import { Avion, EtatHangar, Hangar } from '../../core/api/models';
import { NoticeService } from '../../shared/notice.service';
import { StatusBadgeComponent, statusLabel } from '../../shared/status-badge.component';

interface HangarRow extends Hangar {
  avions: Avion[];
}

@Component({
  selector: 'app-hangars',
  standalone: true,
  imports: [FormsModule, StatusBadgeComponent],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './hangars.component.html',
})
export class HangarsComponent implements OnInit {
  private readonly api = inject(HangarApi);
  private readonly avionApi = inject(AvionApi);
  private readonly notices = inject(NoticeService);

  protected readonly rows = signal<HangarRow[] | null>(null);
  protected readonly showForm = signal(false);
  protected readonly confirming = signal<string | null>(null);
  protected form = { identifier: '', capacite: 2 };
  protected readonly label = statusLabel;

  ngOnInit(): void {
    this.load();
  }

  // Une seule requête pour tous les avions plutôt qu'un appel par hangar.
  protected load(): void {
    forkJoin([this.api.list(), this.avionApi.list()]).subscribe({
      next: ([hangars, avions]) =>
        this.rows.set(hangars.map((h) => ({ ...h, avions: avions.filter((a) => a.hangarId === h.identifier) }))),
      error: (e) => this.notices.error(e),
    });
  }

  protected occupation(row: HangarRow): number {
    return Math.min(100, Math.round((row.avions.length / row.capacite) * 100));
  }

  protected create(): void {
    this.run(this.api.create(this.form), (h) => {
      this.showForm.set(false);
      this.form = { identifier: '', capacite: 2 };
      return `Hangar ${h.identifier} créé`;
    });
  }

  protected changeEtat(row: HangarRow, etat: EtatHangar): void {
    this.run(this.api.changeEtat(row.identifier, etat), () => `Hangar ${row.identifier} : ${statusLabel(etat)}`);
  }

  protected remove(row: HangarRow): void {
    this.confirming.set(null);
    this.run(this.api.delete(row.identifier), () => `Hangar ${row.identifier} supprimé`);
  }

  private run<T>(action: Observable<T>, success: (result: T) => string): void {
    action.subscribe({
      next: (result) => {
        this.notices.ok(success(result));
        this.load();
      },
      error: (e) => this.notices.error(e),
    });
  }
}
