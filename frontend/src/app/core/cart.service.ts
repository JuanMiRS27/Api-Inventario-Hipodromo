import { Injectable, computed, effect, inject, signal } from '@angular/core';
import { AuthService } from './auth.service';
import type { CartItem } from './models';

function loadCart(storageKey: string): CartItem[] {
  try {
    const raw = localStorage.getItem(storageKey);
    if (!raw) return [];
    const parsed = JSON.parse(raw) as CartItem[];
    return parsed.map(normalizeCartItem);
  } catch {
    return [];
  }
}

function normalizeCartItem(x: CartItem): CartItem {
  let kind = x.kind;
  if (!kind) {
    if (x.key.startsWith('product-')) kind = 'product';
    else if (x.key.startsWith('horse-')) kind = 'horse';
  }
  return { ...x, kind };
}

export type CartLineInput = Omit<CartItem, 'qty'> & {
  kind?: 'product' | 'horse';
  maxStock?: number;
};

@Injectable({ providedIn: 'root' })
export class CartService {
  private readonly auth = inject(AuthService);
  private readonly items = signal<CartItem[]>([]);

  readonly lines = this.items.asReadonly();
  readonly totalQty = computed(() => this.items().reduce((a, i) => a + i.qty, 0));
  readonly subtotal = computed(() =>
    this.items().reduce((sum, i) => sum + Number(i.price) * i.qty, 0),
  );

  constructor() {
    effect(() => {
      const userId = this.auth.user()?.userId;
      if (!userId) {
        this.items.set([]);
        return;
      }
      this.items.set(loadCart(this.storageKey(userId)));
    });
  }

  private storageKey(userId: number): string {
    return `cart:user:${userId}`;
  }

  private persist(): void {
    const userId = this.auth.user()?.userId;
    if (!userId) return;
    localStorage.setItem(this.storageKey(userId), JSON.stringify(this.items()));
  }

  add(item: CartLineInput, qty = 1): void {
    const quantity = Math.max(1, Math.floor(Number(qty)) || 1);
    const list = [...this.items()];
    const kind = item.kind ?? (item.key.startsWith('product-') ? 'product' : 'horse');
    const foundIdx = list.findIndex((x) => x.key === item.key);

    if (foundIdx >= 0) {
      const found = list[foundIdx];
      const max = item.maxStock ?? found.maxStock;
      let next = found.qty + quantity;
      if (max != null && max >= 0) next = Math.min(next, max);
      list[foundIdx] = {
        ...found,
        label: item.label || found.label,
        price: Number(item.price),
        qty: next,
        kind: kind || found.kind,
        maxStock: max ?? found.maxStock,
      };
    } else {
      const max = item.maxStock;
      let q = quantity;
      if (max != null && max >= 0) q = Math.min(q, max);
      list.push({
        key: item.key,
        label: item.label,
        price: Number(item.price),
        qty: Math.max(1, q),
        kind,
        maxStock: max,
      });
    }
    this.items.set(list);
    this.persist();
  }

  setQty(key: string, qty: number): void {
    const q = Math.floor(Number(qty));
    if (q <= 0) {
      this.remove(key);
      return;
    }
    const list = this.items().map((i) => {
      if (i.key !== key) return i;
      let next = q;
      if (i.maxStock != null && i.maxStock >= 0) next = Math.min(next, i.maxStock);
      return { ...i, qty: Math.max(1, next) };
    });
    this.items.set(list);
    this.persist();
  }

  remove(key: string): void {
    this.items.set(this.items().filter((i) => i.key !== key));
    this.persist();
  }

  clear(): void {
    this.items.set([]);
    this.persist();
  }

  updateLineStock(key: string, maxStock: number): void {
    this.items.update((list) =>
      list
        .map((i) => {
          if (i.key !== key) return i;
          if (maxStock <= 0) return null;
          const qty = Math.min(i.qty, maxStock);
          return { ...i, maxStock, qty: Math.max(1, qty) };
        })
        .filter((i): i is CartItem => i != null),
    );
    this.persist();
  }
}
