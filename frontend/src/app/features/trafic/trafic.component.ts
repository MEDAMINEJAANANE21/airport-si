import { ChangeDetectionStrategy, Component, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { TraficApi } from '../../core/api/airport-api';
import { EtatPiste, StatutVol, Trafic } from '../../core/api/models';
import { errorMessage } from '../../core/http/api.interceptor';
import { formatHeure } from '../../shared/format';
import { StatusBadgeComponent, statusLabel } from '../../shared/status-badge.component';

@Component({
  selector: 'app-trafic',
  standalone: true,
  imports: [RouterLink, StatusBadgeComponent],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './trafic.component.html',
})
export class TraficComponent implements OnInit {
  private readonly api = inject(TraficApi);

  protected readonly trafic = signal<Trafic | null>(null);
  protected readonly error = signal<string | null>(null);
  protected readonly statuts: StatutVol[] = ['PREVU', 'EN_VOL', 'TERMINE', 'ANNULE'];
  protected readonly etatsPiste: EtatPiste[] = ['LIBRE', 'OCCUPEE', 'MAINTENANCE'];
  protected readonly heure = formatHeure;
  protected readonly label = statusLabel;

  ngOnInit(): void {
    this.load();
  }

  protected load(): void {
    this.api.dashboard().subscribe({
      next: (data) => {
        this.trafic.set(data);
        this.error.set(null);
      },
      error: (e) => this.error.set(errorMessage(e)),
    });
  }
}
