import { ChangeDetectionStrategy, Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Observable } from 'rxjs';
import { PisteApi, PlanningApi } from '../../core/api/airport-api';
import { EtatPiste, Piste, Vol } from '../../core/api/models';
import { formatHeure, fromInputValue } from '../../shared/format';
import { NoticeService } from '../../shared/notice.service';
import { StatusBadgeComponent, statusLabel } from '../../shared/status-badge.component';

@Component({
  selector: 'app-pistes',
  standalone: true,
  imports: [FormsModule, StatusBadgeComponent],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './pistes.component.html',
})
export class PistesComponent implements OnInit {
  private readonly api = inject(PisteApi);
  private readonly planningApi = inject(PlanningApi);
  private readonly notices = inject(NoticeService);

  protected readonly pistes = signal<Piste[] | null>(null);
  protected readonly selected = signal<string | null>(null);
  protected readonly planning = signal<Vol[]>([]);
  protected readonly disponibles = signal<string[] | null>(null);
  protected readonly showForm = signal(false);
  protected readonly confirming = signal<string | null>(null);

  protected form = { identifier: '', longueur: 2500 };
  protected creneau = { debut: '', fin: '' };
  protected readonly heure = formatHeure;
  protected readonly label = statusLabel;

  ngOnInit(): void {
    this.load();
  }

  protected load(): void {
    this.api.list().subscribe({
      next: (pistes) => this.pistes.set(pistes),
      error: (e) => this.notices.error(e),
    });
    const current = this.selected();
    if (current) this.loadPlanning(current);
  }

  protected toggle(piste: Piste): void {
    if (this.selected() === piste.identifier) {
      this.selected.set(null);
      return;
    }
    this.selected.set(piste.identifier);
    this.loadPlanning(piste.identifier);
  }

  protected create(): void {
    this.run(this.api.create(this.form), (p) => {
      this.showForm.set(false);
      this.form = { identifier: '', longueur: 2500 };
      return `Piste ${p.identifier} créée`;
    });
  }

  protected changeEtat(piste: Piste, etat: EtatPiste): void {
    this.run(this.api.changeEtat(piste.identifier, etat), () => `Piste ${piste.identifier} : ${statusLabel(etat)}`);
  }

  protected remove(piste: Piste): void {
    this.confirming.set(null);
    if (this.selected() === piste.identifier) this.selected.set(null);
    this.run(this.api.delete(piste.identifier), () => `Piste ${piste.identifier} supprimée`);
  }

  protected searchCreneau(): void {
    const { debut, fin } = this.creneau;
    this.planningApi.availablePistes(fromInputValue(debut), fromInputValue(fin)).subscribe({
      next: (ids) => this.disponibles.set(ids),
      error: (e) => this.notices.error(e),
    });
  }

  private loadPlanning(pisteId: string): void {
    this.planningApi.planning(pisteId).subscribe({
      next: (vols) => this.planning.set(vols),
      error: (e) => this.notices.error(e),
    });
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
