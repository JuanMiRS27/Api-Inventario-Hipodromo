import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { firstValueFrom } from 'rxjs';
import { AuthService } from '../../core/auth.service';
import { DataStoreService } from '../../core/data-store.service';

@Component({
  selector: 'app-horse-create-page',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatButtonModule,
    MatSnackBarModule,
  ],
  template: `
    <mat-card class="panel">
      <mat-card-header>
        <mat-card-title>Crear ejemplar</mat-card-title>
      </mat-card-header>
      <mat-card-content>
        <form class="form" [formGroup]="form" (ngSubmit)="submit()">
          <mat-form-field>
            <mat-label>Nombre</mat-label>
            <input matInput formControlName="name" />
          </mat-form-field>
          <div class="row2">
            <mat-form-field>
              <mat-label>Padre</mat-label>
              <input matInput formControlName="father" />
            </mat-form-field>
            <mat-form-field>
              <mat-label>Madre</mat-label>
              <input matInput formControlName="mother" />
            </mat-form-field>
          </div>
          <div class="row2">
            <mat-form-field>
              <mat-label>Distancia</mat-label>
              <mat-select formControlName="preferredDistance">
                <mat-option value="CORTAS">CORTAS</mat-option>
                <mat-option value="MILLAS">MILLAS</mat-option>
                <mat-option value="MEDIAS">MEDIAS</mat-option>
                <mat-option value="LARGAS">LARGAS</mat-option>
              </mat-select>
            </mat-form-field>
            <mat-form-field>
              <mat-label>Pista</mat-label>
              <mat-select formControlName="preferredTrack">
                <mat-option value="CESPED">CESPED</mat-option>
                <mat-option value="TIERRA">TIERRA</mat-option>
              </mat-select>
            </mat-form-field>
          </div>
          <mat-form-field>
            <mat-label>Color de pelaje</mat-label>
            <input matInput formControlName="coatColor" />
          </mat-form-field>
          <div class="row2">
            <mat-form-field>
              <mat-label>Precio (USD)</mat-label>
              <input matInput type="number" step="0.01" min="0.01" formControlName="unitPrice" />
            </mat-form-field>
            <mat-form-field>
              <mat-label>Nacimiento</mat-label>
              <input matInput type="date" formControlName="birthDate" />
            </mat-form-field>
          </div>
          <div class="photo">
            <label class="file">
              <span>Foto (opcional)</span>
              <input type="file" accept="image/*" (change)="onFile($event)" />
            </label>
          </div>
          <button mat-flat-button color="primary" type="submit" [disabled]="form.invalid">Guardar</button>
        </form>
      </mat-card-content>
    </mat-card>
  `,
  styles: `
    .panel {
      max-width: 560px;
      border-radius: 18px !important;
    }
    .form {
      display: flex;
      flex-direction: column;
      gap: 6px;
      margin-top: 8px;
    }
    .row2 {
      display: grid;
      grid-template-columns: 1fr 1fr;
      gap: 8px;
    }
    @media (max-width: 700px) {
      .row2 {
        grid-template-columns: 1fr;
      }
      .panel {
        max-width: 100%;
      }
      .form button[type='submit'] {
        width: 100%;
      }
    }
    .photo {
      margin: 8px 0 4px;
    }
    .file {
      display: flex;
      flex-direction: column;
      gap: 4px;
      font-size: 0.88rem;
    }
  `,
})
export class HorseCreatePageComponent {
  private readonly fb = inject(FormBuilder);
  private readonly http = inject(HttpClient);
  private readonly auth = inject(AuthService);
  private readonly data = inject(DataStoreService);
  private readonly router = inject(Router);
  private readonly snack = inject(MatSnackBar);

  photoFile: File | null = null;

  readonly form = this.fb.nonNullable.group({
    name: ['', Validators.required],
    father: ['', Validators.required],
    mother: ['', Validators.required],
    preferredDistance: this.fb.nonNullable.control('CORTAS'),
    preferredTrack: this.fb.nonNullable.control('CESPED'),
    coatColor: ['', Validators.required],
    unitPrice: [0, [Validators.required, Validators.min(0.01)]],
    birthDate: [''],
  });

  onFile(ev: Event): void {
    const input = ev.target as HTMLInputElement;
    this.photoFile = input.files?.[0] ?? null;
  }

  async submit(): Promise<void> {
    if (this.form.invalid || !this.auth.user()) return;
    const v = this.form.getRawValue();
    const created = await firstValueFrom(
      this.http.post<{ id: number }>('/api/v1/horses', {
        name: v.name,
        father: v.father,
        mother: v.mother,
        preferredDistance: v.preferredDistance,
        preferredTrack: v.preferredTrack,
        coatColor: v.coatColor,
        birthDate: v.birthDate || null,
        unitPrice: v.unitPrice,
        createdByUserId: this.auth.user()!.userId,
      }),
    );

    if (this.photoFile) {
      const fd = new FormData();
      fd.append('file', this.photoFile);
      const token = this.auth.token();
      await firstValueFrom(
        this.http.post(`/api/v1/horses/${created.id}/photo`, fd, {
          headers: token ? { Authorization: `Bearer ${token}` } : {},
        }),
      );
      this.photoFile = null;
    }

    this.snack.open('Ejemplar creado', 'OK', { duration: 2500 });
    await this.data.loadAll();
    void this.router.navigate(['/app', 'ejemplar-editar']);
  }
}
