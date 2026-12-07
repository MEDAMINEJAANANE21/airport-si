import { HttpBackend, HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { environment } from '../../../environments/environment';

export interface RuntimeConfig {
  apiBaseUrl: string;
  timeoutMs: number;
  features: {
    demoMode: boolean;
  };
}

const DEFAULT_CONFIG: RuntimeConfig = {
  apiBaseUrl: '',
  timeoutMs: 8000,
  features: { demoMode: false },
};

/**
 * Lue au démarrage depuis /config.json : la même image du front peut viser
 * une autre API sans être reconstruite.
 */
@Injectable({ providedIn: 'root' })
export class RuntimeConfigService {
  // HttpBackend contourne les intercepteurs, qui ont eux-mêmes besoin de cette config.
  private readonly http = new HttpClient(inject(HttpBackend));
  private current: RuntimeConfig = DEFAULT_CONFIG;

  get config(): RuntimeConfig {
    return this.current;
  }

  async load(): Promise<void> {
    if (environment.demo) {
      this.current = { ...DEFAULT_CONFIG, features: { demoMode: true } };
      return;
    }
    try {
      const loaded = await firstValueFrom(this.http.get<Partial<RuntimeConfig>>('config.json'));
      this.current = {
        ...DEFAULT_CONFIG,
        ...loaded,
        features: { ...DEFAULT_CONFIG.features, ...loaded.features },
      };
    } catch {
      this.current = DEFAULT_CONFIG;
    }
  }
}
