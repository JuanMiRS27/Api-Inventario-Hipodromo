import { Component, effect, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { MatDialog } from '@angular/material/dialog';
import { firstValueFrom } from 'rxjs';
import {
  ConfirmDialogComponent,
  type ConfirmDialogData,
} from '../../dialogs/confirm-dialog.component';
import { AuthService } from '../../core/auth.service';
import { DataStoreService } from '../../core/data-store.service';
import type { Horse } from '../../core/models';

@Component({
  selector: 'app-horse-edit-page',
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
        <mat-card-title>Editar ejemplar</mat-card-title>
      </mat-card-header>
      <mat-card-content>
        @if (data.horses().length === 0) {
          <p>No hay ejemplares.</p>
        } @else {
          <mat-form-field class="full">
            <mat-label>Ejemplar</mat-label>
            <mat-select [value]="selectedId" (selectionChange)="onSelect($event.value)">
              @for (h of data.horses(); track h.id) {
                <mat-option [value]="h.id">{{ h.name }}</mat-option>
              }
            </mat-select>
          </mat-form-field>
          <form class="form" [formGroup]="form" (ngSubmit)="save()">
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
            <div class="actions">
              <button mat-flat-button color="primary" type="submit" [disabled]="form.invalid">Guardar</button>
              <button mat-flat-button color="warn" type="button" (click)="remove()">Eliminar</button>
            </div>
          </form>
          <form class="photo" (submit)="$event.preventDefault(); uploadPhoto()">
            <label class="file">
              <span>Foto</span>
              <input type="file" accept="image/*" (change)="onFile($event)" />
            </label>
            <button mat-stroked-button type="button" (click)="uploadPhoto()" [disabled]="!photoFile">
              Subir foto
            </button>
          </form>
        }
      </mat-card-content>
    </mat-card>
  `,
  styles: `
    .panel {
      max-width: 620px;
      border-radius: 18px !important;
    }
    .panel .mat-mdc-card-header {
      margin-bottom: 8px;
    }
    .panel .mat-mdc-card-title {
      margin: 0;
      line-height: 1.28;
    }
    .full {
      width: 100%;
      margin-top: 4px;
      margin-bottom: 8px;
    }
    .form {
      display: flex;
      flex-direction: column;
      gap: 6px;
    }
    .row2 {
      display: grid;
      grid-template-columns: 1fr 1fr;
      gap: 8px;
    }
    .actions {
      display: flex;
      gap: 10px;
      flex-wrap: wrap;
      margin-top: 8px;
    }
    .photo {
      margin-top: 20px;
      padding-top: 16px;
      border-top: 1px dashed color-mix(in srgb, var(--mat-sys-outline) 35%, transparent);
      display: flex;
      flex-wrap: wrap;
      gap: 12px;
      align-items: center;
    }
    .file {
      display: flex;
      flex-direction: column;
      gap: 4px;
      font-size: 0.88rem;
    }
    @media (max-width: 760px) {
      .panel {
        max-width: 100%;
      }
      .row2 {
        grid-template-columns: 1fr;
      }
      .actions {
        flex-direction: column;
      }
      .actions button {
        width: 100%;
      }
      .photo {
        flex-direction: column;
        align-items: stretch;
      }
      .photo button {
        width: 100%;
      }
      .file input[type='file'] {
        width: 100%;
      }
    }
  `,
})
export class HorseEditPageComponent {
  private readonly fb = inject(FormBuilder);
  private readonly http = inject(HttpClient);
  readonly data = inject(DataStoreService);
  private readonly snack = inject(MatSnackBar);
  private readonly auth = inject(AuthService);
  private readonly dialog = inject(MatDialog);

  selectedId: number | null = null;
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

  constructor() {
    effect(() => {
      const list = this.data.horses();
      if (!list.length) return;
      if (this.selectedId === null || !list.some((h) => h.id === this.selectedId)) {
        const first = list[0]!;
        this.selectedId = first.id;
        this.patch(first);
      }
    });
  }

  onSelect(id: number): void {
    this.selectedId = id;
    const h = this.data.horses().find((x) => x.id === id);
    if (h) this.patch(h);
  }

  private patch(h: Horse): void {
    this.form.patchValue({
      name: h.name,
      father: h.father,
      mother: h.mother,
      preferredDistance: h.preferredDistance,
      preferredTrack: h.preferredTrack,
      coatColor: h.coatColor,
      unitPrice: Number(h.unitPrice),
      birthDate: h.birthDate ?? '',
    });
  }

  onFile(ev: Event): void {
    const input = ev.target as HTMLInputElement;
    this.photoFile = input.files?.[0] ?? null;
  }

  async save(): Promise<void> {
    const id = this.selectedId;
    if (id == null || this.form.invalid) return;
    const v = this.form.getRawValue();
    await firstValueFrom(
      this.http.put(`/api/v1/horses/${id}`, {
        name: v.name,
        father: v.father,
        mother: v.mother,
        preferredDistance: v.preferredDistance,
        preferredTrack: v.preferredTrack,
        coatColor: v.coatColor,
        unitPrice: v.unitPrice,
        birthDate: v.birthDate || null,
      }),
    );
    this.snack.open('Ejemplar actualizado', 'OK', { duration: 2500 });
    await this.data.loadAll();
  }

  async remove(): Promise<void> {
    const id = this.selectedId;
    if (id == null) return;
    const name = this.form.getRawValue().name;
    const ref = this.dialog.open<ConfirmDialogComponent, ConfirmDialogData, boolean>(ConfirmDialogComponent, {
      width: 'min(420px, 92vw)',
      data: {
        title: 'Eliminar ejemplar',
        message: `¿Seguro que quieres eliminar «${name}»? Esta acción no se puede deshacer.`,
        confirmText: 'Eliminar',
        destructive: true,
      },
    });
    const ok = await firstValueFrom(ref.afterClosed());
    if (!ok) return;
    await firstValueFrom(this.http.delete(`/api/v1/horses/${id}`));
    this.snack.open('Ejemplar eliminado', 'OK', { duration: 2500 });
    this.selectedId = null;
    await this.data.loadAll();
    const first = this.data.horses()[0];
    if (first) {
      this.selectedId = first.id;
      this.patch(first);
    } else {
      this.form.reset({
        preferredDistance: 'CORTAS',
        preferredTrack: 'CESPED',
        unitPrice: 0,
      });
    }
  }

  async uploadPhoto(): Promise<void> {
    const id = this.selectedId;
    if (id == null || !this.photoFile) {
      this.snack.open('Selecciona una imagen', 'OK', { duration: 2500 });
      return;
    }
    const fd = new FormData();
    fd.append('file', this.photoFile);
    const token = this.auth.token();
    await firstValueFrom(
      this.http.post(`/api/v1/horses/${id}/photo`, fd, {
        headers: token ? { Authorization: `Bearer ${token}` } : {},
      }),
    );
    this.snack.open('Foto subida', 'OK', { duration: 2500 });
    this.photoFile = null;
    await this.data.loadAll();
  }
}
