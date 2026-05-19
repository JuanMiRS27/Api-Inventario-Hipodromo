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
import type { Product } from '../../core/models';

@Component({
  selector: 'app-product-edit-page',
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
        <mat-card-title>Editar producto</mat-card-title>
      </mat-card-header>
      <mat-card-content>
        @if (data.products().length === 0) {
          <p>No hay productos.</p>
        } @else {
          <mat-form-field class="full">
            <mat-label>Producto</mat-label>
            <mat-select [value]="selectedId" (selectionChange)="onSelect($event.value)">
              @for (p of data.products(); track p.id) {
                <mat-option [value]="p.id">{{ p.name }}</mat-option>
              }
            </mat-select>
          </mat-form-field>
          <form class="form" [formGroup]="form" (ngSubmit)="save()">
            <mat-form-field>
              <mat-label>Nombre</mat-label>
              <input matInput formControlName="name" />
            </mat-form-field>
            <mat-form-field>
              <mat-label>Categoría</mat-label>
              <input matInput formControlName="category" />
            </mat-form-field>
            <mat-form-field>
              <mat-label>Descripción</mat-label>
              <textarea matInput rows="3" formControlName="description"></textarea>
            </mat-form-field>
            <div class="row2">
              <mat-form-field>
                <mat-label>Precio</mat-label>
                <input matInput type="number" step="0.01" formControlName="unitPrice" />
              </mat-form-field>
              <mat-form-field>
                <mat-label>Activo</mat-label>
                <mat-select formControlName="active">
                  <mat-option [value]="true">Sí</mat-option>
                  <mat-option [value]="false">No</mat-option>
                </mat-select>
              </mat-form-field>
            </div>
            <div class="actions">
              <button mat-flat-button color="primary" type="submit" [disabled]="form.invalid">Guardar</button>
              <button mat-flat-button color="warn" type="button" (click)="remove()">Eliminar</button>
            </div>
          </form>
          <form class="photo" (submit)="$event.preventDefault(); uploadPhoto()">
            <label class="file">
              <span>Imagen</span>
              <input type="file" accept="image/*" (change)="onFile($event)" />
            </label>
            <button mat-stroked-button type="button" (click)="uploadPhoto()" [disabled]="!photoFile">
              Subir imagen
            </button>
            @if (auth.isStaff()) {
              <button mat-stroked-button type="button" (click)="syncFolderImages()">
                Sincronizar carpeta storage/product-images
              </button>
            }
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
export class ProductEditPageComponent {
  private readonly fb = inject(FormBuilder);
  private readonly http = inject(HttpClient);
  readonly data = inject(DataStoreService);
  readonly auth = inject(AuthService);
  private readonly snack = inject(MatSnackBar);
  private readonly dialog = inject(MatDialog);

  selectedId: number | null = null;
  photoFile: File | null = null;

  readonly form = this.fb.nonNullable.group({
    name: ['', Validators.required],
    category: ['', Validators.required],
    description: [''],
    unitPrice: [0, [Validators.required, Validators.min(0.01)]],
    active: this.fb.nonNullable.control(true),
  });

  constructor() {
    effect(() => {
      const list = this.data.products();
      if (!list.length) return;
      if (this.selectedId === null || !list.some((p) => p.id === this.selectedId)) {
        const first = list[0]!;
        this.selectedId = first.id;
        this.patch(first);
      }
    });
  }

  onSelect(id: number): void {
    this.selectedId = id;
    const p = this.data.products().find((x) => x.id === id);
    if (p) this.patch(p);
  }

  private patch(p: Product): void {
    this.form.patchValue({
      name: p.name,
      category: p.category,
      description: p.description ?? '',
      unitPrice: Number(p.unitPrice),
      active: p.active,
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
      this.http.put(`/api/v1/products/${id}`, {
        name: v.name,
        category: v.category,
        description: v.description || null,
        unitPrice: v.unitPrice,
        active: v.active,
      }),
    );
    this.snack.open('Producto actualizado', 'OK', { duration: 2500 });
    await this.data.loadAll();
  }

  async remove(): Promise<void> {
    const id = this.selectedId;
    if (id == null) return;
    const name = this.form.getRawValue().name;
    const ref = this.dialog.open<ConfirmDialogComponent, ConfirmDialogData, boolean>(ConfirmDialogComponent, {
      width: 'min(420px, 92vw)',
      data: {
        title: 'Eliminar producto',
        message: `¿Seguro que quieres eliminar «${name}»? Esta acción no se puede deshacer.`,
        confirmText: 'Eliminar',
        destructive: true,
      },
    });
    const ok = await firstValueFrom(ref.afterClosed());
    if (!ok) return;
    await firstValueFrom(this.http.delete(`/api/v1/products/${id}`));
    this.snack.open('Producto eliminado', 'OK', { duration: 2500 });
    this.selectedId = null;
    await this.data.loadAll();
    const first = this.data.products()[0];
    if (first) {
      this.selectedId = first.id;
      this.patch(first);
    } else {
      this.form.reset();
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
      this.http.post(`/api/v1/products/${id}/photo`, fd, {
        headers: token ? { Authorization: `Bearer ${token}` } : {},
      }),
    );
    this.snack.open('Imagen subida', 'OK', { duration: 2500 });
    this.photoFile = null;
    await this.data.loadAll();
  }

  async syncFolderImages(): Promise<void> {
    const res = await firstValueFrom(
      this.http.post<{
        filesFound: number;
        productsLinked: number;
        messages: string[];
      }>('/api/v1/product-images/sync-from-folder', {}),
    );
    await this.data.loadAll();
    this.snack.open(
      `Imagenes vinculadas: ${res.productsLinked} de ${res.filesFound} archivos en carpeta`,
      'OK',
      { duration: 5500 },
    );
  }
}
