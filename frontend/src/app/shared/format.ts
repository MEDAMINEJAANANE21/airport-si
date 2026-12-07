const time = new Intl.DateTimeFormat('fr-FR', { hour: '2-digit', minute: '2-digit' });
const dayTime = new Intl.DateTimeFormat('fr-FR', { day: '2-digit', month: 'short', hour: '2-digit', minute: '2-digit' });

export function formatHeure(iso: string): string {
  const date = new Date(iso);
  const today = new Date();
  return date.toDateString() === today.toDateString() ? time.format(date) : dayTime.format(date);
}

/** Valeur attendue par un input datetime-local, à partir d'une date ISO locale. */
export function toInputValue(iso: string): string {
  return iso.slice(0, 16);
}

/** Les inputs datetime-local renvoient "AAAA-MM-JJTHH:mm" ; l'API attend des secondes. */
export function fromInputValue(value: string): string {
  return value.length === 16 ? `${value}:00` : value;
}
