import { Injectable, signal } from '@angular/core';
import type { RecentItem } from './models';

function load(): RecentItem[] {
  try {
    const raw = localStorage.getItem('recent');
    if (!raw) return [];
    return JSON.parse(raw) as RecentItem[];
  } catch {
    return [];
  }
}

@Injectable({ providedIn: 'root' })
export class RecentService {
  private readonly items = signal<RecentItem[]>(load());

  readonly recent = this.items.asReadonly();

  private persist(): void {
    localStorage.setItem('recent', JSON.stringify(this.items()));
  }

  add(type: 'horse' | 'product', id: number, label: string): void {
    const entry: RecentItem = { type, id, label, at: new Date().toISOString() };
    const next = [entry, ...this.items().filter((r) => !(r.type === type && r.id === id))].slice(0, 12);
    this.items.set(next);
    this.persist();
  }
}
