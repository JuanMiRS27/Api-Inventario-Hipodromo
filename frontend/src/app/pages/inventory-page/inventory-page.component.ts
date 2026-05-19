import { DatePipe } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { Component, computed, effect, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { firstValueFrom } from 'rxjs';
import { AuthService } from '../../core/auth.service';
import { DataStoreService } from '../../core/data-store.service';

@Component({
  selector: 'app-inventory-page',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatButtonModule,
    MatSnackBarModule,
    DatePipe,
  ],
  template: `
    <mat-card class="panel">
      <mat-card-header>
        <mat-card-title>Entradas y salidas</mat-card-title>
        <mat-card-subtitle>Registra movimientos de stock por producto</mat-card-subtitle>
      </mat-card-header>
      <mat-card-content>
        <form class="hud" [formGroup]="form" (ngSubmit)="submit()">
          <mat-form-field>
            <mat-label>Producto</mat-label>
            <mat-select formControlName="productId">
              @for (p of data.products(); track p.id) {
                <mat-option [value]="p.id">{{ p.name }}</mat-option>
              }
            </mat-select>
          </mat-form-field>
          <mat-form-field>
            <mat-label>Tipo</mat-label>
            <mat-select formControlName="movementType">
              <mat-option value="ENTRADA">ENTRADA</mat-option>
              <mat-option value="SALIDA">SALIDA</mat-option>
              <mat-option value="AJUSTE">AJUSTE</mat-option>
            </mat-select>
          </mat-form-field>
          <mat-form-field>
            <mat-label>Cantidad</mat-label>
            <input matInput type="number" min="1" formControlName="quantity" />
          </mat-form-field>
          <mat-form-field class="grow">
            <mat-label>Motivo</mat-label>
            <input matInput formControlName="reason" />
          </mat-form-field>
          <button mat-flat-button color="primary" type="submit" [disabled]="form.invalid">Registrar</button>
        </form>

        <div class="search-block">
          <h3>Buscar movimientos</h3>
          <form class="search-grid" [formGroup]="searchForm" (ngSubmit)="applyFilters()">
            <mat-form-field>
              <mat-label>Tipo</mat-label>
              <mat-select formControlName="movementType">
                <mat-option value="">Todos</mat-option>
                <mat-option value="ENTRADA">ENTRADA</mat-option>
                <mat-option value="SALIDA">SALIDA</mat-option>
                <mat-option value="AJUSTE">AJUSTE</mat-option>
              </mat-select>
            </mat-form-field>
            <mat-form-field>
              <mat-label>Producto</mat-label>
              <mat-select formControlName="productId">
                <mat-option [value]="null">Todos</mat-option>
                @for (p of data.products(); track p.id) {
                  <mat-option [value]="p.id">{{ p.name }}</mat-option>
                }
              </mat-select>
            </mat-form-field>
            <mat-form-field>
              <mat-label>Cantidad exacta</mat-label>
              <input matInput type="number" min="1" formControlName="quantity" />
            </mat-form-field>
            <mat-form-field>
              <mat-label>Fecha</mat-label>
              <input matInput type="date" formControlName="date" />
            </mat-form-field>
            <div class="search-actions">
              <button mat-flat-button color="primary" type="submit">Buscar</button>
              <button mat-stroked-button type="button" (click)="clearFilters()">Limpiar filtros</button>
            </div>
          </form>
        </div>

        <div class="feed">
          @for (m of filteredLogs(); track m.id) {
            <div class="log">
              <strong>{{ m.movementType }}</strong>
              - {{ productName(m.productId) }}
              <div class="muted">Cantidad {{ m.quantity }} | {{ m.reason }}</div>
              <div class="date">{{ m.movementDate | date : 'medium' }}</div>
            </div>
          } @empty {
            <p class="empty">Sin movimientos.</p>
          }
        </div>
      </mat-card-content>
    </mat-card>
  `,
  styles: `
    .panel {
      border-radius: 18px !important;
    }
    .hud {
      display: grid;
      grid-template-columns: repeat(4, minmax(120px, 1fr)) minmax(200px, 1.4fr) auto;
      gap: 10px;
      align-items: end;
      margin-top: 8px;
    }
    .grow {
      grid-column: span 1;
    }
    .search-block {
      margin-top: 18px;
      padding-top: 12px;
      border-top: 1px solid color-mix(in srgb, var(--mat-sys-outline) 25%, transparent);
    }
    .search-block h3 {
      margin: 0 0 10px;
      font-size: 1rem;
    }
    .search-grid {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
      gap: 10px;
      align-items: center;
    }
    .search-actions {
      display: grid;
      grid-column: 1 / -1;
      gap: 8px;
      align-self: center;
      justify-content: end;
      grid-template-columns: repeat(2, minmax(148px, 180px));
    }
    .search-actions button {
      width: 100%;
      height: 40px;
    }
    .search-grid .mat-mdc-form-field {
      margin-bottom: 0;
    }
    @media (max-width: 960px) {
      .hud {
        grid-template-columns: 1fr;
      }
      .search-grid {
        grid-template-columns: 1fr;
      }
      .search-actions {
        grid-template-columns: 1fr;
        justify-content: stretch;
      }
    }
    .feed {
      display: flex;
      flex-direction: column;
      gap: 10px;
      margin-top: 20px;
    }
    .log {
      padding: 12px 14px;
      border-radius: 14px;
      border: 1px solid color-mix(in srgb, var(--mat-sys-outline) 28%, transparent);
    }
    .muted {
      font-size: 0.86rem;
      opacity: 0.72;
    }
    .date {
      font-size: 0.8rem;
      opacity: 0.6;
      margin-top: 4px;
    }
    .empty {
      opacity: 0.7;
    }
  `,
})
export class InventoryPageComponent {
  private readonly fb = inject(FormBuilder);
  private readonly http = inject(HttpClient);
  readonly data = inject(DataStoreService);
  private readonly auth = inject(AuthService);
  private readonly snack = inject(MatSnackBar);

  readonly form = this.fb.nonNullable.group({
    productId: [null as number | null, Validators.required],
    movementType: this.fb.nonNullable.control('ENTRADA'),
    quantity: [1, [Validators.required, Validators.min(1)]],
    reason: ['', Validators.required],
  });

  readonly searchForm = this.fb.group({
    movementType: [''],
    productId: [null as number | null],
    quantity: [null as number | null],
    date: [''],
  });

  readonly appliedFilters = signal<{
    movementType: string;
    productId: number | null;
    quantity: number | null;
    date: string;
  }>({
    movementType: '',
    productId: null,
    quantity: null,
    date: '',
  });

  readonly filteredLogs = computed(() => {
    const logs = this.data.stockLogs();
    const { movementType, productId, quantity, date } = this.appliedFilters();

    return logs.filter((m) => {
      const byType = !movementType || m.movementType === movementType;
      const byProduct = productId == null || m.productId === productId;
      const byQuantity = quantity == null || m.quantity === quantity;
      const byDate = !date || m.movementDate.startsWith(date);
      return byType && byProduct && byQuantity && byDate;
    });
  });

  constructor() {
    effect(() => {
      const list = this.data.products();
      if (list.length && this.form.controls.productId.value == null) {
        this.form.patchValue({ productId: list[0]!.id });
      }
    });
  }

  productName(id: number): string {
    return this.data.products().find((p) => p.id === id)?.name ?? 'Producto ' + id;
  }

  clearFilters(): void {
    this.searchForm.patchValue({
      movementType: '',
      productId: null,
      quantity: null,
      date: '',
    });
    this.appliedFilters.set({
      movementType: '',
      productId: null,
      quantity: null,
      date: '',
    });
  }

  applyFilters(): void {
    this.appliedFilters.set({
      movementType: this.searchForm.controls.movementType.value ?? '',
      productId: this.searchForm.controls.productId.value,
      quantity: this.searchForm.controls.quantity.value,
      date: this.searchForm.controls.date.value ?? '',
    });
  }

  async submit(): Promise<void> {
    if (this.form.invalid || !this.auth.user()) return;
    const v = this.form.getRawValue();
    const pid = v.productId!;
    await firstValueFrom(
      this.http.post(`/api/v1/products/${pid}/stock-adjustments`, {
        movementType: v.movementType,
        quantity: v.quantity,
        reason: v.reason,
        performedByUserId: this.auth.user()!.userId,
      }),
    );
    this.snack.open('Movimiento registrado', 'OK', { duration: 2500 });
    this.form.patchValue({ quantity: 1, reason: '' });
    await this.data.loadAll();
  }
}
