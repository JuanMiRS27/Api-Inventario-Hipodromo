import { DOCUMENT } from '@angular/common';
import { Injectable, inject, signal } from '@angular/core';

@Injectable({ providedIn: 'root' })
export class ThemeService {
  private readonly doc = inject(DOCUMENT);
  readonly dark = signal(false);

  constructor() {
    const saved = localStorage.getItem('theme');
    const isDark = saved === 'dark';
    this.doc.documentElement.classList.toggle('equine-dark', isDark);
    this.dark.set(isDark);
  }

  toggle(): void {
    const next = !this.dark();
    this.dark.set(next);
    this.doc.documentElement.classList.toggle('equine-dark', next);
    localStorage.setItem('theme', next ? 'dark' : 'light');
  }
}
