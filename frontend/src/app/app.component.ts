import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { RuntimeConfigService } from './core/config/runtime-config';
import { NoticeService } from './shared/notice.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './app.component.html',
})
export class AppComponent {
  protected readonly demoMode = inject(RuntimeConfigService).config.features.demoMode;
  protected readonly notices = inject(NoticeService);

  protected readonly links = [
    { path: '/trafic', label: 'Trafic' },
    { path: '/vols', label: 'Vols' },
    { path: '/avions', label: 'Flotte' },
    { path: '/hangars', label: 'Hangars' },
    { path: '/pistes', label: 'Pistes' },
  ];
}
