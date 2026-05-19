import { DecimalPipe } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { Component, inject } from '@angular/core';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatButtonModule } from '@angular/material/button';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { firstValueFrom } from 'rxjs';
import { CartService } from '../core/cart.service';
import { DataStoreService } from '../core/data-store.service';
import { RecentService } from '../core/recent.service';
import { horseCatalogPhotoUrl } from '../core/horse-catalog-photo';
import type { Horse } from '../core/models';
import { SecureImgComponent } from '../shared/secure-img.component';

export interface HorseDetailDialogData {
  horse: Horse;
}

@Component({
  selector: 'app-horse-detail-dialog',
  standalone: true,
  imports: [MatDialogModule, MatButtonModule, MatSnackBarModule, DecimalPipe, SecureImgComponent],
  template: `
    <h2 mat-dialog-title>{{ data.horse.name }}</h2>
    <mat-dialog-content class="content">
      <div class="hero">
        <app-secure-img
          [directSrc]="horsePhotoUrl(data.horse.name)"
          [apiPath]="data.horse.photoUrl"
          [hasPhoto]="data.horse.hasPhoto"
          [alt]="data.horse.name"
          imgClass=""
          fallback="https://placehold.co/720x420?text=Sin+foto"
        />
      </div>
      <p class="pedigree">{{ data.horse.father }} × {{ data.horse.mother }}</p>
      <ul class="meta">
        <li>
          <strong>Precio:</strong> {{ data.horse.unitPrice | number : '1.2-2' }} USD
        </li>
        <li><strong>Distancia:</strong> {{ data.horse.preferredDistance }}</li>
        <li><strong>Pista:</strong> {{ data.horse.preferredTrack }}</li>
        <li><strong>Pelaje:</strong> {{ data.horse.coatColor }}</li>
        <li><strong>Nacimiento:</strong> {{ data.horse.birthDate || '—' }}</li>
      </ul>
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button mat-dialog-close>Cerrar</button>
      <button mat-stroked-button color="accent" (click)="buyNow()">Comprar caballo</button>
      <button mat-flat-button color="primary" (click)="addToCart()">Añadir al carrito</button>
    </mat-dialog-actions>
  `,
  styles: `
    .content {
      min-width: min(420px, 88vw);
    }
    .hero {
      border-radius: 14px;
      overflow: hidden;
      aspect-ratio: 16 / 9;
      margin-bottom: 12px;
      border: 1px solid color-mix(in srgb, var(--mat-sys-outline) 40%, transparent);
      background: color-mix(in srgb, var(--mat-sys-surface-container) 55%, transparent);
    }
    .hero app-secure-img {
      display: block;
      width: 100%;
      height: 100%;
      min-height: 0;
    }
    .pedigree {
      margin: 0 0 8px;
      opacity: 0.8;
    }
    .meta {
      margin: 0;
      padding-left: 18px;
      line-height: 1.6;
    }
  `,
})
export class HorseDetailDialogComponent {
  readonly horsePhotoUrl = horseCatalogPhotoUrl;
  readonly data = inject<HorseDetailDialogData>(MAT_DIALOG_DATA);
  private readonly ref = inject(MatDialogRef<HorseDetailDialogComponent>);
  private readonly cart = inject(CartService);
  private readonly http = inject(HttpClient);
  private readonly dataStore = inject(DataStoreService);
  private readonly recent = inject(RecentService);
  private readonly snack = inject(MatSnackBar);

  addToCart(): void {
    const h = this.data.horse;
    this.cart.add(
      {
        key: `horse-${h.id}`,
        label: `Ejemplar ${h.name}`,
        price: Number(h.unitPrice),
        kind: 'horse',
      },
      1,
    );
    this.recent.add('horse', h.id, `Ejemplar: ${h.name}`);
    this.snack.open(`${h.name} añadido al carrito`, 'OK', { duration: 2500 });
    this.ref.close();
  }

  async buyNow(): Promise<void> {
    const h = this.data.horse;
    await firstValueFrom(this.http.post(`/api/v1/horses/${h.id}/purchase`, {}));
    await this.dataStore.loadAll();
    this.snack.open(`Ahora eres propietario de ${h.name}.`, 'OK', { duration: 2800 });
    this.ref.close();
  }
}
