import { Injectable, computed, inject, signal } from '@angular/core';
import { AuthService } from './auth.service';

export type LayoutMode = 'marketplace' | 'panel';

@Injectable({ providedIn: 'root' })
export class UiLayoutService {
  private readonly auth = inject(AuthService);

  readonly mode = signal<LayoutMode>(
    (localStorage.getItem('uiMode') as LayoutMode) || 'marketplace',
  );

  readonly showMarketplaceNav = computed(() => {
    const u = this.auth.user();
    if (!u) return true;
    if (u.role === 'USER') return true;
    return this.mode() === 'marketplace';
  });

  readonly showPanelNav = computed(() => {
    const u = this.auth.user();
    if (!u || u.role === 'USER') return false;
    return this.mode() === 'panel';
  });

  setMode(m: LayoutMode): void {
    this.mode.set(m);
    localStorage.setItem('uiMode', m);
  }

  toggleMode(): void {
    const next = this.mode() === 'marketplace' ? 'panel' : 'marketplace';
    this.setMode(next);
  }
}
