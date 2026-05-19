import { DecimalPipe } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatDialog } from '@angular/material/dialog';
import { MatDividerModule } from '@angular/material/divider';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { MatTooltipModule } from '@angular/material/tooltip';
import { RouterLink } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { AuthService } from '../../core/auth.service';
import { CartService } from '../../core/cart.service';
import { DataStoreService } from '../../core/data-store.service';
import type { CartItem } from '../../core/models';
import {
  ConfirmDialogComponent,
  type ConfirmDialogData,
} from '../../dialogs/confirm-dialog.component';

type PaymentMethod = 'CARD' | 'TRANSFER';

interface CreateSaleRequest {
  customerName: string;
  createdByUserId: number;
  lines: Array<{ productId: number; quantity: number }>;
}

interface SaleResponse {
  id: number;
}

@Component({
  selector: 'app-cart-page',
  standalone: true,
  imports: [
    RouterLink,
    ReactiveFormsModule,
    MatCardModule,
    MatButtonModule,
    MatIconModule,
    MatDividerModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatSnackBarModule,
    MatTooltipModule,
    DecimalPipe,
  ],
  templateUrl: './cart-page.component.html',
  styleUrl: './cart-page.component.scss',
})
export class CartPageComponent implements OnInit {
  readonly cart = inject(CartService);
  private readonly data = inject(DataStoreService);
  private readonly auth = inject(AuthService);
  private readonly http = inject(HttpClient);
  private readonly snack = inject(MatSnackBar);
  private readonly dialog = inject(MatDialog);
  private readonly fb = inject(FormBuilder);

  readonly isPaymentOpen = signal(false);
  readonly isPaying = signal(false);

  readonly productLines = computed(() =>
    this.cart
      .lines()
      .filter((line) => line.kind === 'product' && this.productIdFromKey(line.key) != null),
  );

  readonly hasHorseLines = computed(() => this.cart.lines().some((line) => line.kind === 'horse'));
  readonly payableTotal = computed(() =>
    this.productLines().reduce((sum, line) => sum + this.lineTotal(line), 0),
  );
  readonly payableQty = computed(() => this.productLines().reduce((sum, line) => sum + line.qty, 0));

  readonly paymentForm = this.fb.nonNullable.group({
    customerName: ['', [Validators.required, Validators.minLength(3)]],
    email: ['', [Validators.required, Validators.email]],
    documentNumber: ['', [Validators.required, Validators.minLength(5)]],
    paymentMethod: ['CARD' as PaymentMethod, [Validators.required]],
    cardHolder: ['', [Validators.required, Validators.minLength(3)]],
    cardNumber: ['', [Validators.required, Validators.minLength(13)]],
    cardExpiry: ['', [Validators.required, Validators.minLength(4)]],
    cardCvv: ['', [Validators.required, Validators.minLength(3)]],
  });

  ngOnInit(): void {
    void this.data.loadAll().then(() => this.syncStockFromCatalog());
    const user = this.auth.user();
    this.paymentForm.patchValue({
      customerName: user?.username ?? '',
      email: user?.email ?? '',
    });
  }

  private syncStockFromCatalog(): void {
    for (const line of this.cart.lines()) {
      if (!line.key.startsWith('product-')) continue;
      const id = Number(line.key.slice('product-'.length));
      if (Number.isNaN(id)) continue;
      const p = this.data.products().find((x) => x.id === id);
      if (p) this.cart.updateLineStock(line.key, p.stock);
    }
  }

  maxQty(line: CartItem): number {
    if (line.kind === 'horse') return 99;
    const id = this.productIdFromKey(line.key);
    if (id != null) {
      const p = this.data.products().find((x) => x.id === id);
      if (p) return Math.max(1, p.stock);
    }
    if (line.maxStock != null && line.maxStock >= 0) return Math.max(1, line.maxStock);
    return 999;
  }

  lineTotal(line: CartItem): number {
    return Number(line.price) * line.qty;
  }

  inc(line: CartItem): void {
    const max = this.maxQty(line);
    if (line.qty >= max) {
      this.snack.open('No hay mas stock disponible de este producto.', 'OK', { duration: 3000 });
      return;
    }
    this.cart.setQty(line.key, line.qty + 1);
  }

  dec(line: CartItem): void {
    this.cart.setQty(line.key, line.qty - 1);
  }

  remove(line: CartItem): void {
    this.cart.remove(line.key);
    if (this.cart.lines().length === 0) this.isPaymentOpen.set(false);
  }

  async clear(): Promise<void> {
    const ref = this.dialog.open<ConfirmDialogComponent, ConfirmDialogData, boolean>(
      ConfirmDialogComponent,
      {
        width: 'min(420px, 92vw)',
        data: {
          title: 'Vaciar carrito',
          message: 'Se quitaran todas las lineas del carrito. ¿Continuar?',
          confirmText: 'Vaciar',
          destructive: true,
        },
      },
    );
    const ok = await firstValueFrom(ref.afterClosed());
    if (!ok) return;
    this.cart.clear();
    this.isPaymentOpen.set(false);
    this.snack.open('Carrito vaciado', 'OK', { duration: 2000 });
  }

  openPayment(): void {
    if (this.productLines().length === 0) {
      this.snack.open('Agrega al menos un producto para continuar con el pago.', 'OK', {
        duration: 3200,
      });
      return;
    }
    if (this.hasHorseLines()) {
      this.snack.open('Los ejemplares no se pueden pagar aqui. Retiralos para continuar.', 'OK', {
        duration: 3600,
      });
      return;
    }
    this.syncStockFromCatalog();
    this.isPaymentOpen.set(true);
  }

  closePayment(): void {
    this.isPaymentOpen.set(false);
  }

  get isCardPayment(): boolean {
    return this.paymentForm.controls.paymentMethod.value === 'CARD';
  }

  async payNow(): Promise<void> {
    if (this.isPaying() || this.productLines().length === 0 || this.hasHorseLines()) return;

    const cardControls = [
      this.paymentForm.controls.cardHolder,
      this.paymentForm.controls.cardNumber,
      this.paymentForm.controls.cardExpiry,
      this.paymentForm.controls.cardCvv,
    ];
    if (this.isCardPayment) {
      cardControls.forEach((c) => c.addValidators([Validators.required]));
    } else {
      cardControls.forEach((c) => c.clearValidators());
    }
    cardControls.forEach((c) => c.updateValueAndValidity({ emitEvent: false }));

    if (this.paymentForm.invalid) {
      this.paymentForm.markAllAsTouched();
      return;
    }

    const currentUser = this.auth.user();
    if (!currentUser) {
      this.snack.open('Tu sesion expiro. Inicia sesion nuevamente para pagar.', 'OK', {
        duration: 3500,
      });
      return;
    }

    const lines = this.productLines()
      .map((line) => {
        const productId = this.productIdFromKey(line.key);
        if (productId == null) return null;
        return { productId, quantity: line.qty };
      })
      .filter((line): line is { productId: number; quantity: number } => line != null);

    if (lines.length === 0) return;

    const payload: CreateSaleRequest = {
      customerName: this.paymentForm.controls.customerName.value.trim(),
      createdByUserId: currentUser.userId,
      lines,
    };

    this.isPaying.set(true);
    try {
      const sale = await firstValueFrom(this.http.post<SaleResponse>('/api/v1/sales', payload));
      for (const line of this.productLines()) {
        this.cart.remove(line.key);
      }
      this.isPaymentOpen.set(false);
      void this.data.loadAll().then(() => this.syncStockFromCatalog());
      this.snack.open(`Pago confirmado. Venta #${sale.id} registrada.`, 'OK', { duration: 4200 });
    } finally {
      this.isPaying.set(false);
    }
  }

  private productIdFromKey(key: string): number | null {
    if (!key.startsWith('product-')) return null;
    const id = Number(key.slice('product-'.length));
    return Number.isNaN(id) ? null : id;
  }
}
