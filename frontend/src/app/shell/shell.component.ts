import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { HostListener } from '@angular/core';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { MatSidenavModule } from '@angular/material/sidenav';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatListModule } from '@angular/material/list';
import { MatMenuModule } from '@angular/material/menu';
import { MatBadgeModule } from '@angular/material/badge';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatDividerModule } from '@angular/material/divider';
import { MatTooltipModule } from '@angular/material/tooltip';
import { AuthService } from '../core/auth.service';
import { CartService } from '../core/cart.service';
import { DataStoreService } from '../core/data-store.service';
import { ThemeService } from '../core/theme.service';
import { UiLayoutService } from '../core/ui-layout.service';
import { environment } from '../../environments/environment';

interface NavLink {
  path: string;
  label: string;
  icon: string;
}

@Component({
  selector: 'app-shell',
  standalone: true,
  imports: [
    RouterOutlet,
    RouterLink,
    RouterLinkActive,
    MatSidenavModule,
    MatToolbarModule,
    MatButtonModule,
    MatIconModule,
    MatListModule,
    MatMenuModule,
    MatBadgeModule,
    MatProgressSpinnerModule,
    MatDividerModule,
    MatTooltipModule,
  ],
  templateUrl: './shell.component.html',
  styleUrl: './shell.component.scss',
})
export class ShellComponent implements OnInit {
  readonly auth = inject(AuthService);
  readonly cart = inject(CartService);
  readonly data = inject(DataStoreService);
  private readonly router = inject(Router);
  readonly theme = inject(ThemeService);
  readonly ui = inject(UiLayoutService);

  readonly appVersion = environment.appVersion;
  private readonly viewportWidth = signal(typeof window !== 'undefined' ? window.innerWidth : 1200);
  readonly isMobile = computed(() => this.viewportWidth() < 900);
  readonly mobileDrawerOpen = signal(false);

  readonly navLinks = computed<NavLink[]>(() => {
    const u = this.auth.user();
    const mode = this.ui.mode();
    if (!u) return [];
    if (u.role === 'USER' || mode === 'marketplace') {
      return [
        { path: 'inicio', label: 'Inicio', icon: 'home' },
        { path: 'ejemplares', label: 'Ejemplares', icon: 'horseshoe' },
        { path: 'productos', label: 'Productos', icon: 'inventory_2' },
        { path: 'pedidos', label: 'Pedidos', icon: 'receipt_long' },
        { path: 'carreras', label: 'Carreras', icon: 'flag' },
        { path: 'carrito', label: 'Carrito', icon: 'shopping_cart' },
      ];
    }
    const links: NavLink[] = [
      { path: 'dashboard', label: 'Dashboard', icon: 'analytics' },
      { path: 'panel-carreras', label: 'Carreras', icon: 'flag' },
      { path: 'producto-nuevo', label: 'Crear producto', icon: 'add_box' },
      { path: 'producto-editar', label: 'Editar producto', icon: 'edit' },
      { path: 'ejemplar-nuevo', label: 'Crear ejemplar', icon: 'add_circle' },
      { path: 'ejemplar-editar', label: 'Editar ejemplar', icon: 'draw' },
      { path: 'inventario', label: 'Inventario', icon: 'swap_vert' },
      { path: 'registro-ejemplares', label: 'Registro Ejemplares', icon: 'assignment' },
    ];
    if (u.role === 'ADMIN') {
      links.splice(1, 0, { path: 'usuarios', label: 'Usuarios', icon: 'group' });
    }
    return links;
  });

  readonly shellTitle = computed(() => {
    const u = this.auth.user();
    if (!u) return '';
    if (u.role === 'USER' || this.ui.mode() === 'marketplace') return 'Marketplace';
    return u.role === 'ADMIN' ? 'Panel administrador' : 'Panel operador';
  });

  readonly initials = computed(() => {
    const name = this.auth.user()?.username ?? '';
    if (!name) return 'U';
    return name
      .split(' ')
      .filter(Boolean)
      .slice(0, 2)
      .map((x) => x[0]!.toUpperCase())
      .join('');
  });

  ngOnInit(): void {
    void this.data.loadAll();
  }

  @HostListener('window:resize')
  onResize(): void {
    this.viewportWidth.set(window.innerWidth);
    if (!this.isMobile()) {
      this.mobileDrawerOpen.set(false);
    }
  }

  retryDataLoad(): void {
    void this.data.loadAll();
  }

  canSwitchMode(): boolean {
    const r = this.auth.user()?.role;
    return r === 'ADMIN' || r === 'OPERADOR';
  }

  modeButtonLabel(): string {
    if (this.ui.mode() === 'marketplace') {
      return this.auth.user()?.role === 'ADMIN' ? 'Panel admin' : 'Panel operador';
    }
    return 'Ir al marketplace';
  }

  toggleMode(): void {
    this.ui.toggleMode();
    if (this.ui.mode() === 'panel') {
      void this.router.navigate(['/app', 'dashboard']);
    } else {
      void this.router.navigate(['/app', 'inicio']);
    }
  }

  logout(): void {
    this.auth.logout();
  }

  shouldCloseDrawerAfterNav(): boolean {
    return this.isMobile();
  }

  toggleDrawer(): void {
    if (!this.isMobile()) return;
    this.mobileDrawerOpen.update((v) => !v);
  }

  closeDrawerAfterNav(): void {
    if (this.isMobile()) {
      this.mobileDrawerOpen.set(false);
    }
  }
}
