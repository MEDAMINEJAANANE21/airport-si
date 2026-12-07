import { ChangeDetectionStrategy, Component, computed, input } from '@angular/core';

const LABELS: Record<string, string> = {
  DISPONIBLE: 'Disponible',
  MAINTENANCE: 'Maintenance',
  EN_VOL: 'En vol',
  PLEIN: 'Plein',
  LIBRE: 'Libre',
  OCCUPEE: 'Occupée',
  PREVU: 'Prévu',
  TERMINE: 'Terminé',
  ANNULE: 'Annulé',
};

const TONES: Record<string, string> = {
  DISPONIBLE: 'ok',
  LIBRE: 'ok',
  PREVU: 'info',
  EN_VOL: 'active',
  OCCUPEE: 'active',
  PLEIN: 'warn',
  MAINTENANCE: 'warn',
  TERMINE: 'muted',
  ANNULE: 'muted',
};

export function statusLabel(value: string): string {
  return LABELS[value] ?? value;
}

@Component({
  selector: 'app-status',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `<span [class]="'badge badge-' + tone()">{{ label() }}</span>`,
})
export class StatusBadgeComponent {
  readonly value = input.required<string>();
  protected readonly label = computed(() => statusLabel(this.value()));
  protected readonly tone = computed(() => TONES[this.value()] ?? 'muted');
}
