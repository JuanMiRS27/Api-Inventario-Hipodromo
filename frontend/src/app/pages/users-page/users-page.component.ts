import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { MatDividerModule } from '@angular/material/divider';
import { firstValueFrom } from 'rxjs';
import { DataStoreService } from '../../core/data-store.service';
import type { AccessUser, UserRole } from '../../core/models';

@Component({
  selector: 'app-users-page',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatButtonModule,
    MatSnackBarModule,
    MatDividerModule,
  ],
  template: `
    <div class="grid">
      <mat-card class="panel">
        <mat-card-header>
          <mat-card-title>Nuevo usuario</mat-card-title>
          <mat-card-subtitle>ADMIN, OPERADOR o USER</mat-card-subtitle>
        </mat-card-header>
        <mat-card-content>
          <form class="form" [formGroup]="form" (ngSubmit)="create()">
            <mat-form-field>
              <mat-label>Usuario</mat-label>
              <input matInput formControlName="username" />
            </mat-form-field>
            <mat-form-field>
              <mat-label>Email</mat-label>
              <input matInput type="email" formControlName="email" />
            </mat-form-field>
            <mat-form-field>
              <mat-label>Contraseña</mat-label>
              <input matInput type="password" formControlName="password" />
            </mat-form-field>
            <mat-form-field>
              <mat-label>Rol</mat-label>
              <mat-select formControlName="role">
                <mat-option value="USER">USER</mat-option>
                <mat-option value="OPERADOR">OPERADOR</mat-option>
                <mat-option value="ADMIN">ADMIN</mat-option>
              </mat-select>
            </mat-form-field>
            <mat-form-field>
              <mat-label>Estado</mat-label>
              <mat-select formControlName="active">
                <mat-option [value]="true">Activo</mat-option>
                <mat-option [value]="false">Inactivo</mat-option>
              </mat-select>
            </mat-form-field>
            <button mat-flat-button color="primary" type="submit" [disabled]="form.invalid">
              Crear
            </button>
          </form>
        </mat-card-content>
      </mat-card>

      <mat-card class="panel wide">
        <mat-card-header>
          <mat-card-title>Usuarios</mat-card-title>
        </mat-card-header>
        <mat-card-content>
          <div class="list">
            @for (u of data.users(); track u.id) {
              <div class="user">
                <div>
                  <strong>{{ u.username }}</strong>
                  <div class="muted">{{ u.email }} · {{ u.role }} · {{ u.active ? 'Activo' : 'Inactivo' }}</div>
                </div>
                <div class="actions">
                  <button mat-stroked-button type="button" (click)="toggle(u)">
                    {{ u.active ? 'Desactivar' : 'Activar' }}
                  </button>
                  <button mat-flat-button color="warn" type="button" (click)="remove(u)">Eliminar</button>
                </div>
              </div>
              <mat-divider />
            }
          </div>
        </mat-card-content>
      </mat-card>
    </div>
  `,
  styles: `
    .grid {
      display: grid;
      grid-template-columns: 1fr 1.2fr;
      gap: 18px;
      align-items: start;
    }
    @media (max-width: 960px) {
      .grid {
        grid-template-columns: 1fr;
      }
    }
    .panel {
      border-radius: 18px !important;
    }
    .form {
      display: flex;
      flex-direction: column;
      gap: 6px;
      margin-top: 8px;
    }
    .list {
      display: flex;
      flex-direction: column;
      gap: 0;
      margin-top: 8px;
    }
    .user {
      display: flex;
      justify-content: space-between;
      gap: 12px;
      align-items: center;
      padding: 14px 0;
      flex-wrap: wrap;
    }
    .actions {
      display: flex;
      gap: 8px;
      flex-wrap: wrap;
    }
    .muted {
      font-size: 0.86rem;
      opacity: 0.72;
    }
  `,
})
export class UsersPageComponent {
  private readonly fb = inject(FormBuilder);
  private readonly http = inject(HttpClient);
  readonly data = inject(DataStoreService);
  private readonly snack = inject(MatSnackBar);

  readonly form = this.fb.nonNullable.group({
    username: ['', Validators.required],
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required, Validators.minLength(6)]],
    role: this.fb.nonNullable.control<UserRole>('USER', Validators.required),
    active: this.fb.nonNullable.control<boolean>(true),
  });

  async create(): Promise<void> {
    if (this.form.invalid) return;
    const v = this.form.getRawValue();
    await firstValueFrom(
      this.http.post('/api/v1/users', {
        username: v.username,
        email: v.email,
        password: v.password,
        role: v.role,
        active: v.active,
      }),
    );
    this.snack.open('Usuario creado', 'OK', { duration: 2500 });
    this.form.reset({ role: 'USER', active: true });
    await this.data.loadAll();
  }

  async toggle(u: AccessUser): Promise<void> {
    await firstValueFrom(
      this.http.put(`/api/v1/users/${u.id}`, {
        username: u.username,
        email: u.email,
        role: u.role,
        active: !u.active,
      }),
    );
    await this.data.loadAll();
  }

  async remove(u: AccessUser): Promise<void> {
    await firstValueFrom(this.http.delete(`/api/v1/users/${u.id}`));
    this.snack.open('Usuario eliminado', 'OK', { duration: 2500 });
    await this.data.loadAll();
  }
}
