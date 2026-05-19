import { DecimalPipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { MatCardModule } from '@angular/material/card';
import { MatDialog } from '@angular/material/dialog';
import { MatButtonModule } from '@angular/material/button';
import { MatChipsModule } from '@angular/material/chips';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { CartService } from '../../core/cart.service';
import {
  ProductDetailDialogComponent,
  type ProductDetailDialogData,
} from '../../dialogs/product-detail-dialog.component';
import { DataStoreService } from '../../core/data-store.service';
import { RecentService } from '../../core/recent.service';
import { SecureImgComponent } from '../../shared/secure-img.component';
import type { Product } from '../../core/models';

type SortKey = 'name' | 'priceAsc' | 'priceDesc' | 'stockDesc';

@Component({
  selector: 'app-products-page',
  standalone: true,
  imports: [
    MatCardModule,
    MatButtonModule,
    MatChipsModule,
    MatIconModule,
    MatSnackBarModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    DecimalPipe,
    SecureImgComponent,
  ],
  template: `
    <div class="head">
      <h2>Cuidado equino</h2>
      <p class="lead">Productos para higiene, suplementos y bienestar del ejemplar de competición.</p>
    </div>

    <div class="filters" role="search" aria-label="Filtros de productos">
      <mat-form-field class="filter-search" appearance="outline" subscriptSizing="dynamic">
        <mat-label>Buscar</mat-label>
        <input
          matInput
          #searchIn
          [value]="searchQuery()"
          (input)="onSearchInput(searchIn.value)"
          autocomplete="off"
        />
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
      <mat-form-field class="filter-select" appearance="outline" subscriptSizing="dynamic">
        <mat-label>Categoría</mat-label>
        <mat-select
          [value]="categoryFilter()"
          (selectionChange)="categoryFilter.set($event.value)"
          aria-label="Filtrar por categoría"
        >
          <mat-option value="__all__">Todas</mat-option>
          @for (c of categories(); track c) {
            <mat-option [value]="c">{{ c }}</mat-option>
          }
        </mat-select>
      </mat-form-field>
      <mat-form-field class="filter-select" appearance="outline" subscriptSizing="dynamic">
        <mat-label>Ordenar</mat-label>
        <mat-select
          [value]="sortBy()"
          (selectionChange)="onSortChange($event.value)"
          aria-label="Ordenar listado"
        >
          <mat-option value="name">Nombre (A-Z)</mat-option>
          <mat-option value="priceAsc">Precio: menor a mayor</mat-option>
          <mat-option value="priceDesc">Precio: mayor a menor</mat-option>
          <mat-option value="stockDesc">Más stock primero</mat-option>
        </mat-select>
      </mat-form-field>
    </div>

    @if (filteredProducts().length === 0) {
      <mat-card class="empty-filter">
        <mat-card-content>
          <p>No hay productos que coincidan con la búsqueda o el filtro.</p>
          <button mat-stroked-button type="button" (click)="resetFilters()">Restablecer filtros</button>
        </mat-card-content>
      </mat-card>
    } @else {
      <div class="grid page-card-grid">
        @for (p of filteredProducts(); track p.id) {
          <mat-card
            class="card"
            (click)="open(p)"
            (keyup.enter)="open(p)"
            tabindex="0"
            role="button"
            [attr.aria-label]="'Ver detalle de ' + p.name"
          >
            <div class="media card-media">
              <app-secure-img
                [apiPath]="p.photoUrl"
                [hasPhoto]="p.hasPhoto"
                [alt]="p.name"
                fallback="https://placehold.co/600x380?text=Producto"
              />
            </div>
            <mat-card-content>
              <h3>{{ p.name }}</h3>
              <p class="muted">{{ p.category }}</p>
              <div class="row">
                <span class="price">{{ p.unitPrice | number : '1.2-2' }} USD</span>
                <mat-chip [class.low-stock]="p.stock > 0 && p.stock < 5">Stock {{ p.stock }}</mat-chip>
              </div>
              <div class="card-actions">
                <button
                  mat-stroked-button
                  type="button"
                  class="add-btn"
                  (click)="quickAdd($event, p)"
                  [attr.aria-label]="'Añadir ' + p.name + ' al carrito'"
                >
                  <mat-icon aria-hidden="true">add_shopping_cart</mat-icon>
                  Añadir al carrito
                </button>
              </div>
            </mat-card-content>
          </mat-card>
        }
      </div>
    }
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
    .filters {
      display: grid;
      grid-template-columns: 1fr minmax(150px, 200px) minmax(170px, 220px);
      gap: 12px;
      margin-bottom: 20px;
      align-items: flex-start;
    }
    @media (max-width: 900px) {
      .filters {
        grid-template-columns: 1fr;
      }
    }
    .filter-search {
      width: 100%;
    }
    .filter-select {
      width: 100%;
    }
    .empty-filter {
      border-radius: 16px !important;
      margin-bottom: 16px;
    }
    .empty-filter p {
      margin: 0 0 12px;
      opacity: 0.85;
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
      margin: 0 0 10px;
      font-size: 0.88rem;
      opacity: 0.75;
    }
    .row {
      display: flex;
      align-items: center;
      justify-content: space-between;
      gap: 10px;
      flex-wrap: wrap;
      margin-top: auto;
      padding-top: 8px;
    }
    .price {
      font-weight: 800;
      font-size: 1.05rem;
    }
    mat-chip.low-stock {
      border: 1px solid color-mix(in srgb, var(--mat-sys-tertiary) 55%, transparent);
    }
    .card-actions {
      margin-top: 12px;
      padding-top: 4px;
    }
    .add-btn {
      width: 100%;
      border-radius: 12px !important;
      font-weight: 600;
    }
    .add-btn mat-icon {
      margin-right: 6px;
      font-size: 20px;
      width: 20px;
      height: 20px;
    }
  `,
})
export class ProductsPageComponent {
  readonly data = inject(DataStoreService);
  private readonly dialog = inject(MatDialog);
  private readonly recent = inject(RecentService);
  private readonly cart = inject(CartService);
  private readonly snack = inject(MatSnackBar);

  readonly searchQuery = signal('');
  readonly categoryFilter = signal<string>('__all__');
  readonly sortBy = signal<SortKey>('name');

  readonly categories = computed(() => {
    const set = new Set(this.data.products().map((p) => p.category));
    return [...set].sort((a, b) => a.localeCompare(b));
  });

  readonly filteredProducts = computed(() => {
    let list = [...this.data.products()];
    const q = this.searchQuery().trim().toLowerCase();
    if (q) {
      list = list.filter((p) => {
        const desc = (p.description ?? '').toLowerCase();
        return (
          p.name.toLowerCase().includes(q) ||
          p.category.toLowerCase().includes(q) ||
          desc.includes(q)
        );
      });
    }
    const cat = this.categoryFilter();
    if (cat !== '__all__') {
      list = list.filter((p) => p.category === cat);
    }
    const sort = this.sortBy();
    switch (sort) {
      case 'priceAsc':
        list.sort((a, b) => Number(a.unitPrice) - Number(b.unitPrice));
        break;
      case 'priceDesc':
        list.sort((a, b) => Number(b.unitPrice) - Number(a.unitPrice));
        break;
      case 'stockDesc':
        list.sort((a, b) => b.stock - a.stock);
        break;
      default:
        list.sort((a, b) => a.name.localeCompare(b.name, 'es'));
    }
    return list;
  });

  onSearchInput(value: string): void {
    this.searchQuery.set(value);
  }

  clearSearch(): void {
    this.searchQuery.set('');
  }

  resetFilters(): void {
    this.searchQuery.set('');
    this.categoryFilter.set('__all__');
    this.sortBy.set('name');
  }

  onSortChange(value: string): void {
    const allowed: SortKey[] = ['name', 'priceAsc', 'priceDesc', 'stockDesc'];
    if (allowed.includes(value as SortKey)) {
      this.sortBy.set(value as SortKey);
    }
  }

  quickAdd(ev: Event, p: Product): void {
    ev.stopPropagation();
    if (p.stock < 1) {
      this.snack.open('Este producto no tiene stock.', 'OK', { duration: 2800 });
      return;
    }
    this.cart.add(
      {
        key: `product-${p.id}`,
        label: p.name,
        price: Number(p.unitPrice),
        kind: 'product',
        maxStock: p.stock,
      },
      1,
    );
    this.snack.open(`${p.name} añadido al carrito`, 'OK', { duration: 2200 });
  }

  open(p: Product): void {
    this.recent.add('product', p.id, `Producto: ${p.name}`);
    this.dialog.open<ProductDetailDialogComponent, ProductDetailDialogData>(ProductDetailDialogComponent, {
      width: 'min(560px, 94vw)',
      data: { product: p },
    });
  }
}
