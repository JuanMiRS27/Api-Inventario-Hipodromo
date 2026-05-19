import { DatePipe } from '@angular/common';
import { Component, computed, inject } from '@angular/core';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { RouterLink } from '@angular/router';
import { DataStoreService } from '../../core/data-store.service';

@Component({
  selector: 'app-dashboard-page',
  standalone: true,
  imports: [MatCardModule, MatIconModule, MatButtonModule, RouterLink, DatePipe],
  template: `
    <div class="summary-grid" aria-label="Resumen del inventario">
      <a mat-stroked-button class="stat-tile" [routerLink]="['/app', 'productos']">
        <mat-icon aria-hidden="true">inventory_2</mat-icon>
        <div class="stat-body">
          <span class="stat-value">{{ productCount() }}</span>
          <span class="stat-label">Productos</span>
        </div>
      </a>
      <a mat-stroked-button class="stat-tile" [routerLink]="['/app', 'ejemplares']">
        <mat-icon aria-hidden="true" svgIcon="horseshoe" />
        <div class="stat-body">
          <span class="stat-value">{{ horseCount() }}</span>
          <span class="stat-label">Ejemplares</span>
        </div>
      </a>
    </div>

    <mat-card class="panel">
      <mat-card-header>
        <mat-icon mat-card-avatar>shield</mat-icon>
        <mat-card-title>Registro de auditoría</mat-card-title>
        <mat-card-subtitle>Acciones recientes sobre ejemplares, productos e inventario</mat-card-subtitle>
      </mat-card-header>
      <mat-card-content>
        <div class="feed">
          @for (l of data.auditLogs(); track l.id) {
            <div class="log">
              <div class="log-top">
                <strong>{{ l.action }}</strong>
                <span class="pill">{{ l.entityType }}</span>
              </div>
              <div class="muted">{{ l.username }} ({{ l.role }}) · ID {{ l.entityId ?? '—' }}</div>
              @if (l.details) {
                <div class="details">{{ l.details }}</div>
              }
              <div class="date">{{ l.actionDate | date : 'medium' }}</div>
            </div>
          } @empty {
            <p class="empty">Sin eventos todavía.</p>
          }
        </div>
      </mat-card-content>
    </mat-card>
  `,
  styles: `
    .summary-grid {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
      gap: 14px;
      margin-bottom: 22px;
    }
    .stat-tile {
      display: flex !important;
      align-items: center;
      gap: 14px;
      padding: 16px 18px !important;
      border-radius: 16px !important;
      text-align: left;
      text-decoration: none;
      height: auto !important;
      justify-content: flex-start;
      border-width: 1px !important;
    }
    .stat-tile mat-icon {
      font-size: 32px;
      width: 32px;
      height: 32px;
      opacity: 0.85;
    }
    .stat-tile.muted mat-icon {
      opacity: 0.7;
    }
    .panel {
      border-radius: 18px !important;
      margin-bottom: 18px;
    }
    .feed {
      display: flex;
      flex-direction: column;
      gap: 10px;
      margin-top: 8px;
    }
    .log {
      padding: 14px 16px;
      border-radius: 14px;
      border: 1px solid color-mix(in srgb, var(--mat-sys-outline) 28%, transparent);
      background: color-mix(in srgb, var(--mat-sys-surface-container-low) 90%, transparent);
    }
    .log-top {
      display: flex;
      align-items: center;
      gap: 10px;
      flex-wrap: wrap;
      margin-bottom: 4px;
    }
    .pill {
      font-size: 0.72rem;
      text-transform: uppercase;
      letter-spacing: 0.08em;
      padding: 2px 10px;
      border-radius: 999px;
      background: color-mix(in srgb, var(--mat-sys-primary) 12%, transparent);
    }
    .muted {
      font-size: 0.86rem;
      opacity: 0.72;
    }
    .details {
      margin-top: 6px;
      font-size: 0.9rem;
    }
    .date {
      margin-top: 6px;
      font-size: 0.8rem;
      opacity: 0.6;
    }
    .empty {
      opacity: 0.7;
    }
  `,
})
export class DashboardPageComponent {
  readonly data = inject(DataStoreService);

  readonly productCount = computed(() => this.data.products().length);
  readonly horseCount = computed(() => this.data.horses().length);
}
