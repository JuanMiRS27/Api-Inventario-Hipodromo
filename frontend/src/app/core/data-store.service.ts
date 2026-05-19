import { HttpClient } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { firstValueFrom, timeout } from 'rxjs';
import { AuthService } from './auth.service';
import type {
  AccessUser,
  AuditLog,
  Horse,
  InventoryMovement,
  OwnedHorse,
  Product,
  Race,
  Sale,
} from './models';

@Injectable({ providedIn: 'root' })
export class DataStoreService {
  private readonly http = inject(HttpClient);
  private readonly auth = inject(AuthService);
  private readonly requestTimeoutMs = 15000;

  readonly horses = signal<Horse[]>([]);
  readonly products = signal<Product[]>([]);
  readonly users = signal<AccessUser[]>([]);
  readonly stockLogs = signal<InventoryMovement[]>([]);
  readonly auditLogs = signal<AuditLog[]>([]);
  readonly ownedHorses = signal<OwnedHorse[]>([]);
  readonly races = signal<Race[]>([]);
  readonly sales = signal<Sale[]>([]);

  /** Carga inicial o refresco del catálogo y datos de panel. */
  readonly isLoading = signal(false);
  readonly loadError = signal<string | null>(null);

  private loadGeneration = 0;

  async loadAll(): Promise<void> {
    const gen = ++this.loadGeneration;
    this.isLoading.set(true);
    this.loadError.set(null);
    try {
      const role = this.auth.user()?.role;
      const [horses, products] = await Promise.all([
        this.getWithTimeout<Horse[]>('/api/v1/horses'),
        this.getWithTimeout<Product[]>('/api/v1/products'),
      ]);
      if (gen !== this.loadGeneration) {
        return;
      }
      this.horses.set(horses);
      this.products.set(products);
      const [owned, races] = await Promise.all([
        this.getWithTimeout<OwnedHorse[]>('/api/v1/horses/owned'),
        this.getWithTimeout<Race[]>('/api/v1/races'),
      ]);
      if (gen !== this.loadGeneration) {
        return;
      }
      this.ownedHorses.set(owned);
      this.races.set(races);
      if (role === 'USER' || role === 'ADMIN' || role === 'OPERADOR') {
        this.sales.set(await this.getWithTimeout<Sale[]>('/api/v1/sales/mine'));
      } else {
        this.sales.set([]);
      }

      if (role === 'ADMIN') {
        this.users.set(await this.getWithTimeout<AccessUser[]>('/api/v1/users'));
      } else {
        this.users.set([]);
      }

      if (role === 'ADMIN' || role === 'OPERADOR') {
        const [stock, audit] = await Promise.all([
          this.getWithTimeout<InventoryMovement[]>('/api/v1/products/stock-adjustments'),
          this.getWithTimeout<AuditLog[]>('/api/v1/audit-logs'),
        ]);
        if (gen !== this.loadGeneration) {
          return;
        }
        this.stockLogs.set(stock);
        this.auditLogs.set(audit);
      } else {
        this.stockLogs.set([]);
        this.auditLogs.set([]);
      }
    } catch {
      if (gen !== this.loadGeneration) {
        return;
      }
      this.loadError.set(
        'No se pudieron cargar los datos. Comprueba que la API esté en marcha y vuelve a intentarlo.',
      );
      this.ownedHorses.set([]);
      this.races.set([]);
      this.sales.set([]);
    } finally {
      if (gen === this.loadGeneration) {
        this.isLoading.set(false);
      }
    }
  }

  private getWithTimeout<T>(url: string): Promise<T> {
    return firstValueFrom(this.http.get<T>(url).pipe(timeout(this.requestTimeoutMs)));
  }
}
