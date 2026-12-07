import { Injectable, signal } from '@angular/core';
import { errorMessage } from '../core/http/api.interceptor';

export interface Notice {
  kind: 'ok' | 'error';
  text: string;
}

@Injectable({ providedIn: 'root' })
export class NoticeService {
  readonly current = signal<Notice | null>(null);
  private timer?: ReturnType<typeof setTimeout>;

  ok(text: string): void {
    this.show({ kind: 'ok', text });
  }

  error(error: unknown): void {
    this.show({ kind: 'error', text: errorMessage(error) });
  }

  dismiss(): void {
    clearTimeout(this.timer);
    this.current.set(null);
  }

  private show(notice: Notice): void {
    clearTimeout(this.timer);
    this.current.set(notice);
    // Une erreur reste plus longtemps : on a le temps de la lire avant de corriger.
    this.timer = setTimeout(() => this.current.set(null), notice.kind === 'error' ? 8000 : 3500);
  }
}
