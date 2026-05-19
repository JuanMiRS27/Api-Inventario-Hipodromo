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

interface HorseRegistryMovement {
  id: number;
  horseId: number;
  horseName: string;
  movementType: 'ENTRADA' | 'SALIDA';
  quantity: number;
  reason: string;
  performedByUserId: number;
  performedByUsername: string;
  movementDate: string;
}

@Component({
  selector: 'app-horse-registry-page',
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
        <mat-card-title>Registro Ejemplares</mat-card-title>
        <mat-card-subtitle>Entradas y salidas de ejemplares</mat-card-subtitle>
      </mat-card-header>
      <mat-card-content>
        <form class="hud" [formGroup]="form" (ngSubmit)="submit()">
          <mat-form-field>
            <mat-label>Ejemplar</mat-label>
            <mat-select formControlName="horseId">
              @for (h of data.horses(); track h.id) {
                <mat-option [value]="h.id">{{ h.name }}</mat-option>
              }
            </mat-select>
          </mat-form-field>
          <mat-form-field>
            <mat-label>Tipo</mat-label>
            <mat-select formControlName="movementType">
              <mat-option value="ENTRADA">ENTRADA</mat-option>
              <mat-option value="SALIDA">SALIDA</mat-option>
            </mat-select>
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
              </mat-select>
            </mat-form-field>
            <mat-form-field>
              <mat-label>Ejemplar</mat-label>
              <mat-select formControlName="horseId">
                <mat-option [value]="null">Todos</mat-option>
                @for (h of data.horses(); track h.id) {
                  <mat-option [value]="h.id">{{ h.name }}</mat-option>
                }
              </mat-select>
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
          @for (m of filteredMovements(); track m.id) {
            <div class="log">
              <strong>{{ m.movementType }}</strong> - {{ m.horseName }}
              <div class="muted">{{ m.reason }}</div>
              <div class="date">{{ m.movementDate | date : 'medium' }} · {{ m.performedByUsername }}</div>
            </div>
          } @empty {
            <p class="empty">Sin registros de ejemplares.</p>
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
      grid-template-columns: repeat(2, minmax(140px, 1fr)) minmax(260px, 1.6fr) auto;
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
export class HorseRegistryPageComponent {
  private readonly fb = inject(FormBuilder);
  private readonly http = inject(HttpClient);
  readonly data = inject(DataStoreService);
  private readonly auth = inject(AuthService);
  private readonly snack = inject(MatSnackBar);

  readonly movements = signal<HorseRegistryMovement[]>([]);
  readonly sortedMovements = computed(() =>
    [...this.movements()].sort((a, b) => new Date(b.movementDate).getTime() - new Date(a.movementDate).getTime()),
  );
  readonly searchForm = this.fb.group({
    movementType: [''],
    horseId: [null as number | null],
    date: [''],
  });
  readonly appliedFilters = signal<{
    movementType: string;
    horseId: number | null;
    date: string;
  }>({
    movementType: '',
    horseId: null,
    date: '',
  });
  readonly filteredMovements = computed(() => {
    const rows = this.sortedMovements();
    const { movementType, horseId, date } = this.appliedFilters();
    return rows.filter((m) => {
      const byType = !movementType || m.movementType === movementType;
      const byHorse = horseId == null || m.horseId === horseId;
      const byDate = !date || m.movementDate.startsWith(date);
      return byType && byHorse && byDate;
    });
  });

  readonly form = this.fb.nonNullable.group({
    horseId: [null as number | null, Validators.required],
    movementType: this.fb.nonNullable.control<'ENTRADA' | 'SALIDA'>('ENTRADA'),
    reason: ['', Validators.required],
  });

  constructor() {
    effect(() => {
      const list = this.data.horses();
      if (list.length && this.form.controls.horseId.value == null) {
        this.form.patchValue({ horseId: list[0]!.id });
      }
    });
    void this.loadMovements();
  }

  async loadMovements(): Promise<void> {
    const list = await firstValueFrom(this.http.get<HorseRegistryMovement[]>('/api/v1/horses/registry-movements'));
    this.movements.set(list);
  }

  applyFilters(): void {
    this.appliedFilters.set({
      movementType: this.searchForm.controls.movementType.value ?? '',
      horseId: this.searchForm.controls.horseId.value,
      date: this.searchForm.controls.date.value ?? '',
    });
  }

  clearFilters(): void {
    this.searchForm.patchValue({
      movementType: '',
      horseId: null,
      date: '',
    });
    this.appliedFilters.set({
      movementType: '',
      horseId: null,
      date: '',
    });
  }

  async submit(): Promise<void> {
    if (this.form.invalid || !this.auth.user()) return;
    const v = this.form.getRawValue();
    const horseId = v.horseId!;
    await firstValueFrom(
      this.http.post(`/api/v1/horses/registry-movements/${horseId}`, {
        movementType: v.movementType,
        reason: v.reason,
        performedByUserId: this.auth.user()!.userId,
      }),
    );
    this.snack.open('Registro de ejemplar guardado', 'OK', { duration: 2500 });
    this.form.patchValue({ reason: '' });
    await this.loadMovements();
  }
}
