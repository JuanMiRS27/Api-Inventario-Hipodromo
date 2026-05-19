import { DecimalPipe } from '@angular/common';
import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { CartService } from '../core/cart.service';
import { RecentService } from '../core/recent.service';
import type { Product } from '../core/models';
import { SecureImgComponent } from '../shared/secure-img.component';

export interface ProductDetailDialogData {
  product: Product;
}

@Component({
  selector: 'app-product-detail-dialog',
  standalone: true,
  imports: [
    MatDialogModule,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
    FormsModule,
    MatSnackBarModule,
    SecureImgComponent,
    DecimalPipe,
  ],
  template: `
    <h2 mat-dialog-title>{{ data.product.name }}</h2>
    <mat-dialog-content class="content">
      <div class="hero">
        <app-secure-img
          [apiPath]="data.product.photoUrl"
          [hasPhoto]="data.product.hasPhoto"
          [alt]="data.product.name"
          fallback="https://placehold.co/720x420?text=Producto"
        />
      </div>
      <p class="cat">{{ data.product.category }}</p>
      <p class="desc">{{ data.product.description || 'Sin descripción.' }}</p>
      <div class="row">
        <span
          ><strong>Precio:</strong> {{ data.product.unitPrice | number : '1.2-2' }} USD</span
        >
        <span><strong>Stock:</strong> {{ data.product.stock }}</span>
        <span><strong>Activo:</strong> {{ data.product.active ? 'Sí' : 'No' }}</span>
      </div>
      <mat-form-field class="qty">
        <mat-label>Cantidad</mat-label>
        <input matInput type="number" min="1" name="qty" [(ngModel)]="qtyNum" />
      </mat-form-field>
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button mat-dialog-close>Cerrar</button>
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
    .cat {
      margin: 0 0 6px;
      opacity: 0.75;
      font-size: 0.9rem;
    }
    .desc {
      margin: 0 0 12px;
      line-height: 1.45;
    }
    .row {
      display: flex;
      flex-wrap: wrap;
      gap: 12px 20px;
      margin-bottom: 8px;
      font-size: 0.92rem;
    }
    .qty {
      width: 120px;
    }
  `,
})
export class ProductDetailDialogComponent {
  readonly data = inject<ProductDetailDialogData>(MAT_DIALOG_DATA);
  private readonly ref = inject(MatDialogRef<ProductDetailDialogComponent>);
  private readonly cart = inject(CartService);
  private readonly recent = inject(RecentService);
  private readonly snack = inject(MatSnackBar);

  qtyNum = 1;

  addToCart(): void {
    const p = this.data.product;
    const q = Math.max(1, Number(this.qtyNum) || 1);
    this.cart.add(
      {
        key: `product-${p.id}`,
        label: p.name,
        price: Number(p.unitPrice),
        kind: 'product',
        maxStock: p.stock,
      },
      q,
    );
    this.recent.add('product', p.id, `Producto: ${p.name}`);
    this.snack.open(`${p.name} añadido al carrito`, 'OK', { duration: 2500 });
    this.ref.close();
  }
}
