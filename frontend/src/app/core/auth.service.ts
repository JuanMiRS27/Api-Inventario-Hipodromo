import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { tap } from 'rxjs/operators';
import type { AuthResponse, AuthUser } from './models';

function parseMe(): AuthUser | null {
  try {
    const raw = localStorage.getItem('me');
    if (!raw) return null;
    return JSON.parse(raw) as AuthUser;
  } catch {
    return null;
  }
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);

  readonly token = signal<string | null>(localStorage.getItem('token'));
  readonly user = signal<AuthUser | null>(parseMe());

  readonly isStaff = computed(() => {
    const r = this.user()?.role;
    return r === 'ADMIN' || r === 'OPERADOR';
  });

  persist(auth: AuthResponse): void {
    localStorage.setItem('token', auth.token);
    localStorage.setItem(
      'me',
      JSON.stringify({
        userId: auth.userId,
        username: auth.username,
        email: auth.email,
        role: auth.role,
      }),
    );
    this.token.set(auth.token);
    this.user.set({
      userId: auth.userId,
      username: auth.username,
      email: auth.email,
      role: auth.role,
    });
  }

  clearSession(): void {
    localStorage.removeItem('token');
    localStorage.removeItem('me');
    localStorage.removeItem('uiMode');
    this.token.set(null);
    this.user.set(null);
  }

  refreshMe() {
    return this.http.get<AuthResponse>('/api/v1/auth/me').pipe(tap((a) => this.persist(a)));
  }

  async ensureSessionValid(): Promise<boolean> {
    if (!this.token()) return false;
    try {
      await firstValueFrom(this.refreshMe());
      return true;
    } catch {
      this.clearSession();
      return false;
    }
  }

  login(email: string, password: string) {
    return this.http
      .post<AuthResponse>('/api/v1/auth/login', { email, password })
      .pipe(tap((a) => this.persist(a)));
  }

  register(username: string, email: string, password: string) {
    return this.http.post<AuthResponse>('/api/v1/auth/register', { username, email, password });
  }

  logout(): void {
    this.clearSession();
    void this.router.navigate(['/auth']);
  }
}
