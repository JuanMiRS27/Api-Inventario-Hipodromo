import { DecimalPipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { MatCardModule } from '@angular/material/card';
import { MatDialog } from '@angular/material/dialog';
import { MatIconModule } from '@angular/material/icon';
import { MatChipsModule } from '@angular/material/chips';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import {
  HorseDetailDialogComponent,
  type HorseDetailDialogData,
} from '../../dialogs/horse-detail-dialog.component';
import { DataStoreService } from '../../core/data-store.service';
import { RecentService } from '../../core/recent.service';
import { horseCatalogPhotoUrl } from '../../core/horse-catalog-photo';
import { SecureImgComponent } from '../../shared/secure-img.component';
import type { Horse } from '../../core/models';

@Component({
  selector: 'app-horses-page',
  standalone: true,
  imports: [
    MatCardModule,
    MatIconModule,
    MatChipsModule,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
    DecimalPipe,
    SecureImgComponent,
  ],
  template: `
    <div class="head">
      <h2>Marketplace de ejemplares</h2>
      <p class="lead">Pedigrí, distancia preferida y pista — selecciona una ficha para ver el detalle.</p>
    </div>

    <div class="search-wrap" role="search" aria-label="Buscar ejemplares">
      <mat-form-field class="search-field" appearance="outline" subscriptSizing="dynamic">
        <mat-label>Buscar por nombre</mat-label>
        <input matInput #q [value]="searchQuery()" (input)="onSearchInput(q.value)" autocomplete="off" />
        @if (searchQuery()) {
          <button
            mat-icon-button
            matSuffix
            type="button"
            (click)="clearSearch()"
            aria-label="Limpiar búsqueda"
          >
            <mat-icon>close</mat-icon>
          </button>
        }
      </mat-form-field>
    </div>

    @if (data.horses().length === 0) {
      <mat-card class="empty-card">
        <mat-card-content>
          <mat-icon class="empty-ico" svgIcon="horseshoe" aria-hidden="true" />
          <h3>No hay ejemplares en el catálogo</h3>
          <p>
            La base de datos no tiene registros en la tabla de ejemplares (suele pasar si la base se creó antes de
            añadir los datos de ejemplo). Solución: cargar el script de inicialización o pedir a un administrador
            que dé de alta ejemplares desde el panel.
          </p>
          <p class="hint">
            Con Docker, puedes recrear la base con datos completos:
            <code>docker compose down -v</code> y luego <code>docker compose up postgres -d</code>, y volver a
            arrancar Spring. O ejecuta <code>database/seed-horses-if-empty.sql</code> en PostgreSQL.
          </p>
          <button mat-flat-button color="primary" type="button" (click)="refresh()">Actualizar lista</button>
        </mat-card-content>
      </mat-card>
    } @else if (filteredHorses().length === 0) {
      <mat-card class="empty-filter">
        <mat-card-content>
          <p>No hay ejemplares que coincidan con «{{ searchQuery().trim() }}».</p>
          <button mat-stroked-button type="button" (click)="clearSearch()">Limpiar búsqueda</button>
        </mat-card-content>
      </mat-card>
    }
    <div class="grid page-card-grid">
      @for (h of filteredHorses(); track h.id) {
        <mat-card
          class="card"
          (click)="open(h)"
          (keyup.enter)="open(h)"
          tabindex="0"
          role="button"
          [attr.aria-label]="'Ver detalle de ' + h.name"
        >
          <div class="media card-media">
            <app-secure-img
              [directSrc]="horsePhotoUrl(h.name)"
              [apiPath]="h.photoUrl"
              [hasPhoto]="h.hasPhoto"
              [alt]="h.name"
              fallback="https://placehold.co/600x380?text=Sin+Foto"
            />
          </div>
          <mat-card-content>
            <h3>{{ h.name }}</h3>
            <p class="muted">{{ h.father }} × {{ h.mother }}</p>
            <mat-chip-set class="chip-row">
              <mat-chip>{{ h.preferredDistance }}</mat-chip>
              <mat-chip>{{ h.preferredTrack }}</mat-chip>
              <mat-chip>{{ h.coatColor }}</mat-chip>
            </mat-chip-set>
            <div class="price-row">
              <span class="price">{{ h.unitPrice | number : '1.2-2' }} USD</span>
            </div>
          </mat-card-content>
        </mat-card>
      }
    </div>
  `,
  styles: `
    .head {
      margin-bottom: 18px;
    }
    h2 {
      margin: 0 0 6px;
      font-size: 1.55rem;
      font-weight: 800;
      letter-spacing: -0.03em;
    }
    .lead {
      margin: 0;
      opacity: 0.72;
      max-width: 640px;
      line-height: 1.45;
    }
    .search-wrap {
      margin-bottom: 18px;
      max-width: 420px;
    }
    .search-field {
      width: 100%;
    }
    .empty-filter {
      margin-bottom: 20px;
      border-radius: 18px !important;
      max-width: 480px;
    }
    .empty-filter p {
      margin: 0 0 12px;
      opacity: 0.88;
    }
    .empty-card {
      margin-bottom: 20px;
      border-radius: 18px !important;
      max-width: 560px;
    }
    .empty-card h3 {
      margin: 8px 0 10px;
      font-size: 1.1rem;
    }
    .empty-card p {
      margin: 0 0 10px;
      line-height: 1.5;
      opacity: 0.88;
      font-size: 0.92rem;
    }
    .empty-ico {
      font-size: 40px;
      width: 40px;
      height: 40px;
      opacity: 0.6;
    }
    .hint {
      font-size: 0.82rem !important;
      opacity: 0.75 !important;
    }
    .hint code {
      font-size: 0.78rem;
      padding: 2px 6px;
      border-radius: 6px;
      background: color-mix(in srgb, var(--mat-sys-surface-container-highest) 80%, transparent);
    }
    .grid {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
      gap: 18px;
      align-items: stretch;
    }
    .card {
      cursor: pointer;
      border-radius: 18px !important;
      overflow: hidden;
      transition: transform 0.18s ease, box-shadow 0.18s ease;
      outline: none;
      display: flex;
      flex-direction: column;
      height: 100%;
    }
    .card:hover,
    .card:focus-visible {
      transform: translateY(-4px);
      box-shadow: 0 18px 36px rgba(0, 0, 0, 0.18);
    }
    .card ::ng-deep .mat-mdc-card-content {
      flex: 1;
      display: flex;
      flex-direction: column;
    }
    h3 {
      margin: 10px 0 4px;
      font-size: 1.08rem;
      line-height: 1.25;
      display: -webkit-box;
      -webkit-line-clamp: 2;
      -webkit-box-orient: vertical;
      overflow: hidden;
      min-height: 2.5em;
    }
    .muted {
      margin: 0 0 8px;
      font-size: 0.88rem;
      opacity: 0.75;
    }
    mat-chip-set.chip-row {
      margin-top: 4px;
    }
    .price-row {
      margin-top: auto;
      padding-top: 12px;
    }
    .price {
      font-weight: 800;
      font-size: 1.05rem;
    }
  `,
})
export class HorsesPageComponent {
  readonly data = inject(DataStoreService);
  private readonly dialog = inject(MatDialog);
  private readonly recent = inject(RecentService);
  readonly horsePhotoUrl = horseCatalogPhotoUrl;

  readonly searchQuery = signal('');

  readonly filteredHorses = computed(() => {
    const q = this.searchQuery().trim().toLowerCase();
    const list = this.data.horses();
    if (!q) return list;
    return list.filter((h) => {
      const hay = [h.name, h.father, h.mother, h.coatColor, h.preferredDistance, h.preferredTrack]
        .join(' ')
        .toLowerCase();
      return hay.includes(q);
    });
  });

  onSearchInput(value: string): void {
    this.searchQuery.set(value);
  }

  clearSearch(): void {
    this.searchQuery.set('');
  }

  refresh(): void {
    void this.data.loadAll();
  }

  open(h: Horse): void {
    this.recent.add('horse', h.id, `Ejemplar: ${h.name}`);
    this.dialog.open<HorseDetailDialogComponent, HorseDetailDialogData>(HorseDetailDialogComponent, {
      width: 'min(560px, 94vw)',
      data: { horse: h },
    });
  }
}
