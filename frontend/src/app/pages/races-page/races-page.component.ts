import { DecimalPipe } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { Component, computed, inject, signal } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { firstValueFrom } from 'rxjs';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatSelectModule } from '@angular/material/select';
import { MatInputModule } from '@angular/material/input';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { AuthService } from '../../core/auth.service';
import { DataStoreService } from '../../core/data-store.service';
import type { Race } from '../../core/models';
import { SecureImgComponent } from '../../shared/secure-img.component';

@Component({
  selector: 'app-races-page',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    MatCardModule,
    MatButtonModule,
    MatIconModule,
    MatFormFieldModule,
    MatSelectModule,
    MatInputModule,
    MatSnackBarModule,
    DecimalPipe,
    SecureImgComponent,
  ],
  template: `
    <div class="head">
      <h2>Carreras</h2>
      <p class="lead">Cronograma, inscripción de caballos y resultados oficiales.</p>
    </div>

    @if (isStaffPanel()) {
      <mat-card class="manage-card">
        <mat-card-header>
          <mat-icon mat-card-avatar>event</mat-icon>
          <mat-card-title>Gestión de carreras</mat-card-title>
          <mat-card-subtitle>Crear nuevas carreras con distancia, pista, cupo y premios</mat-card-subtitle>
        </mat-card-header>
        <mat-card-content>
          <form class="race-form" [formGroup]="raceForm" (ngSubmit)="createRace()">
            <div class="grid">
              <mat-form-field appearance="outline">
                <mat-label>Nombre</mat-label>
                <input matInput formControlName="name" />
              </mat-form-field>
              <mat-form-field appearance="outline">
                <mat-label>Distancia</mat-label>
                <mat-select formControlName="distanceType">
                  <mat-option value="CORTAS">CORTAS</mat-option>
                  <mat-option value="MILLAS">MILLAS</mat-option>
                  <mat-option value="MEDIAS">MEDIAS</mat-option>
                  <mat-option value="LARGAS">LARGAS</mat-option>
                </mat-select>
              </mat-form-field>
              <mat-form-field appearance="outline">
                <mat-label>Pista</mat-label>
                <mat-select formControlName="trackType">
                  <mat-option value="CESPED">CESPED</mat-option>
                  <mat-option value="TIERRA">TIERRA</mat-option>
                </mat-select>
              </mat-form-field>
              <mat-form-field appearance="outline">
                <mat-label>Cupo máximo</mat-label>
                <input matInput type="number" min="2" max="40" formControlName="maxParticipants" />
              </mat-form-field>
              <mat-form-field appearance="outline">
                <mat-label>Premio 1° (USD)</mat-label>
                <input matInput type="number" min="0" step="0.01" formControlName="prizeFirst" />
              </mat-form-field>
              <mat-form-field appearance="outline">
                <mat-label>Premio 2° (USD)</mat-label>
                <input matInput type="number" min="0" step="0.01" formControlName="prizeSecond" />
              </mat-form-field>
              <mat-form-field appearance="outline">
                <mat-label>Premio 3° (USD)</mat-label>
                <input matInput type="number" min="0" step="0.01" formControlName="prizeThird" />
              </mat-form-field>
            </div>
            <mat-form-field appearance="outline">
              <mat-label>Descripción</mat-label>
              <input matInput formControlName="description" />
            </mat-form-field>
            <button mat-flat-button color="primary" type="submit">Crear carrera</button>
          </form>
        </mat-card-content>
      </mat-card>
    }

    @if (data.races().length === 0) {
      <mat-card class="empty">
        <mat-card-content>
          <mat-icon>flag</mat-icon>
          <p>Aún no hay carreras programadas.</p>
        </mat-card-content>
      </mat-card>
    } @else {
      <div class="list">
        @for (race of sortedRaces(); track race.id) {
          <mat-card class="race-card">
            <mat-card-content>
              <div class="row top">
                <div>
                  <h3>{{ race.name }}</h3>
                  <p class="muted">{{ race.description }}</p>
                </div>
                <span class="status" [class.open]="race.status === 'OPEN'" [class.done]="race.status === 'FINISHED'">
                  {{ race.status }}
                </span>
              </div>

              <div class="meta">
                <span>{{ race.distanceType }}</span>
                <span>{{ race.trackType }}</span>
                <span>{{ race.enrolledCount }}/{{ race.maxParticipants }} cupos</span>
              </div>

              <div class="prizes">
                <span>1°: {{ race.prizeFirst | number : '1.2-2' }} USD</span>
                <span>2°: {{ race.prizeSecond | number : '1.2-2' }} USD</span>
                <span>3°: {{ race.prizeThird | number : '1.2-2' }} USD</span>
              </div>

              @if (isStaffPanel()) {
                <div class="staff-actions">
                  <button
                    mat-stroked-button
                    type="button"
                    [disabled]="race.status !== 'OPEN' || race.enrolledCount <= 0"
                    (click)="startRace(race)"
                  >
                    Iniciar carrera
                  </button>
                  <button
                    mat-stroked-button
                    type="button"
                    [color]="race.visibleInMarketplace ? 'warn' : 'primary'"
                    (click)="toggleVisibility(race)"
                  >
                    {{ race.visibleInMarketplace ? 'Eliminar de vista usuario' : 'Restaurar en vista usuario' }}
                  </button>
                </div>
              }

              @if (race.status !== 'FINISHED') {
                <div class="register">
                  <mat-form-field appearance="outline">
                    <mat-label>Caballo a inscribir</mat-label>
                    <mat-select [value]="selectedHorseByRace()[race.id] ?? null" (valueChange)="setHorse(race.id, $event)">
                      @for (h of data.ownedHorses(); track h.ownershipId) {
                        <mat-option [value]="h.horseId">{{ h.horseName }} ({{ h.preferredDistance }} · {{ h.preferredTrack }})</mat-option>
                      }
                    </mat-select>
                  </mat-form-field>
                  <button
                    mat-flat-button
                    color="primary"
                    type="button"
                    [disabled]="race.status !== 'OPEN' || race.enrolledCount >= race.maxParticipants || !selectedHorseByRace()[race.id]"
                    (click)="register(race)"
                  >
                    Inscribir caballo
                  </button>
                </div>
              }

              @if (isStaffPanel()) {
                <div class="result-grid">
                  <mat-form-field appearance="outline">
                    <mat-label>1er lugar</mat-label>
                    <mat-select [value]="podiumFor(race.id).first" (valueChange)="setPodium(race.id, 'first', $event)">
                      @for (p of race.participants; track p.registrationId) {
                        <mat-option [value]="p.horseId">{{ p.horseName }}</mat-option>
                      }
                    </mat-select>
                  </mat-form-field>
                  <mat-form-field appearance="outline">
                    <mat-label>2do lugar</mat-label>
                    <mat-select [value]="podiumFor(race.id).second" (valueChange)="setPodium(race.id, 'second', $event)">
                      <mat-option [value]="null">Sin definir</mat-option>
                      @for (p of race.participants; track p.registrationId) {
                        <mat-option [value]="p.horseId">{{ p.horseName }}</mat-option>
                      }
                    </mat-select>
                  </mat-form-field>
                  <mat-form-field appearance="outline">
                    <mat-label>3er lugar</mat-label>
                    <mat-select [value]="podiumFor(race.id).third" (valueChange)="setPodium(race.id, 'third', $event)">
                      <mat-option [value]="null">Sin definir</mat-option>
                      @for (p of race.participants; track p.registrationId) {
                        <mat-option [value]="p.horseId">{{ p.horseName }}</mat-option>
                      }
                    </mat-select>
                  </mat-form-field>
                </div>
                <button mat-flat-button color="primary" type="button" (click)="saveResult(race)">
                  Guardar resultado
                </button>
              }

              @if (race.result) {
                <div class="result-view">
                  <strong>Resultado</strong>
                  <span>1° {{ race.result.firstHorseName }} ({{ race.result.awardedFirst | number : '1.2-2' }} USD)</span>
                  @if (race.result.secondHorseName) {
                    <span>2° {{ race.result.secondHorseName }} ({{ race.result.awardedSecond | number : '1.2-2' }} USD)</span>
                  }
                  @if (race.result.thirdHorseName) {
                    <span>3° {{ race.result.thirdHorseName }} ({{ race.result.awardedThird | number : '1.2-2' }} USD)</span>
                  }
                </div>
              }

              <div class="participants">
                @for (p of race.participants; track p.registrationId) {
                  <div class="horse-pill">
                    <div class="thumb">
                      <app-secure-img
                        [apiPath]="p.horsePhotoUrl"
                        [hasPhoto]="p.horseHasPhoto"
                        [alt]="p.horseName"
                        fallback="https://placehold.co/64x64?text=H"
                      />
                    </div>
                    <span>{{ p.horseName }}</span>
                  </div>
                } @empty {
                  <span class="muted">Sin caballos inscritos aún.</span>
                }
              </div>
            </mat-card-content>
          </mat-card>
        }
      </div>
    }
  `,
  styles: `
    .head {
      margin-bottom: 16px;
    }
    .lead {
      opacity: 0.75;
      margin: 4px 0 0;
    }
    .manage-card {
      margin-bottom: 16px;
      border-radius: 16px !important;
    }
    .race-form {
      display: grid;
      gap: 10px;
    }
    .grid {
      display: grid;
      grid-template-columns: repeat(4, minmax(0, 1fr));
      gap: 10px;
    }
    .empty {
      max-width: 480px;
      border-radius: 16px !important;
    }
    .empty mat-card-content {
      display: flex;
      gap: 10px;
      align-items: center;
    }
    .list {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(320px, 1fr));
      gap: 14px;
      align-items: start;
    }
    .race-card {
      border-radius: 16px !important;
      overflow: hidden;
    }
    .race-card mat-card-content {
      display: grid;
      gap: 10px;
    }
    h3 {
      margin: 0;
      font-size: 1.08rem;
    }
    .row.top {
      display: flex;
      justify-content: space-between;
      gap: 12px;
      align-items: flex-start;
    }
    .muted {
      margin: 4px 0 0;
      opacity: 0.72;
      font-size: 0.9rem;
      overflow-wrap: anywhere;
    }
    .status {
      font-size: 0.74rem;
      padding: 4px 10px;
      border-radius: 999px;
      border: 1px solid color-mix(in srgb, var(--mat-sys-outline) 40%, transparent);
    }
    .status.open {
      color: #2e8b57;
      border-color: color-mix(in srgb, #2e8b57 45%, transparent);
    }
    .status.done {
      color: #9b7a00;
      border-color: color-mix(in srgb, #9b7a00 45%, transparent);
    }
    .meta,
    .prizes {
      display: flex;
      flex-wrap: wrap;
      gap: 8px 14px;
      font-size: 0.87rem;
      opacity: 0.88;
    }
    .staff-actions {
      display: flex;
      gap: 8px;
      flex-wrap: wrap;
    }
    .register {
      display: grid;
      grid-template-columns: minmax(220px, 1fr) auto;
      gap: 10px;
      align-items: center;
    }
    .result-grid {
      display: grid;
      grid-template-columns: repeat(3, minmax(0, 1fr));
      gap: 8px;
    }
    .result-view {
      display: flex;
      flex-direction: column;
      gap: 3px;
      font-size: 0.9rem;
    }
    .participants {
      display: flex;
      flex-wrap: wrap;
      gap: 8px;
    }
    .horse-pill {
      display: inline-flex;
      align-items: center;
      gap: 7px;
      padding: 6px 10px;
      border-radius: 999px;
      border: 1px solid color-mix(in srgb, var(--mat-sys-outline) 28%, transparent);
      white-space: nowrap;
      background: color-mix(in srgb, var(--mat-sys-surface-container-low) 80%, transparent);
    }
    .thumb {
      width: 24px;
      height: 24px;
      border-radius: 50%;
      overflow: hidden;
      flex-shrink: 0;
    }
    .thumb app-secure-img {
      display: block;
      width: 100%;
      height: 100%;
    }
    @media (max-width: 1000px) {
      .grid {
        grid-template-columns: repeat(2, minmax(0, 1fr));
      }
    }
    @media (max-width: 900px) {
      .list {
        grid-template-columns: 1fr;
      }
      .register {
        grid-template-columns: 1fr;
      }
      .result-grid {
        grid-template-columns: 1fr;
      }
    }
  `,
})
export class RacesPageComponent {
  readonly data = inject(DataStoreService);
  readonly auth = inject(AuthService);
  private readonly route = inject(ActivatedRoute);
  private readonly fb = inject(FormBuilder);
  private readonly http = inject(HttpClient);
  private readonly snack = inject(MatSnackBar);

  readonly selectedHorseByRace = signal<Record<number, number | null>>({});
  readonly podiumByRace = signal<Record<number, { first: number | null; second: number | null; third: number | null }>>({});

  readonly raceForm = this.fb.nonNullable.group({
    name: ['', [Validators.required, Validators.minLength(4)]],
    description: ['', [Validators.required, Validators.minLength(10)]],
    distanceType: ['CORTAS', Validators.required],
    trackType: ['CESPED', Validators.required],
    maxParticipants: [8, [Validators.required, Validators.min(2), Validators.max(40)]],
    prizeFirst: [1000, [Validators.required, Validators.min(0)]],
    prizeSecond: [400, [Validators.required, Validators.min(0)]],
    prizeThird: [200, [Validators.required, Validators.min(0)]],
  });

  readonly sortedRaces = computed(() =>
    this.filteredRacesForRole(),
  );

  readonly isStaff = computed(() => {
    const role = this.auth.user()?.role;
    return role === 'ADMIN' || role === 'OPERADOR';
  });

  readonly isStaffPanel = computed(() => {
    const routePath = this.route.snapshot.routeConfig?.path;
    return this.isStaff() && routePath === 'panel-carreras';
  });

  private filteredRacesForRole(): Race[] {
    const all = [...this.data.races()].sort(
      (a, b) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime(),
    );
    if (this.isStaff()) return all;
    return all.filter((r) => r.visibleInMarketplace).slice(0, 8);
  }

  setHorse(raceId: number, horseId: number | null): void {
    this.selectedHorseByRace.update((x) => ({ ...x, [raceId]: horseId }));
  }

  setPodium(raceId: number, slot: 'first' | 'second' | 'third', horseId: number | null): void {
    this.podiumByRace.update((state) => {
      const current = state[raceId] ?? { first: null, second: null, third: null };
      return { ...state, [raceId]: { ...current, [slot]: horseId } };
    });
  }

  podiumFor(raceId: number): { first: number | null; second: number | null; third: number | null } {
    return this.podiumByRace()[raceId] ?? { first: null, second: null, third: null };
  }

  async createRace(): Promise<void> {
    if (!this.isStaffPanel()) return;
    if (this.raceForm.invalid) {
      this.raceForm.markAllAsTouched();
      return;
    }
    await firstValueFrom(this.http.post('/api/v1/races', this.raceForm.getRawValue()));
    await this.data.loadAll();
    this.snack.open('Carrera creada en cronograma', 'OK', { duration: 2600 });
    this.raceForm.patchValue({
      name: '',
      description: '',
      distanceType: 'CORTAS',
      trackType: 'CESPED',
      maxParticipants: 8,
      prizeFirst: 1000,
      prizeSecond: 400,
      prizeThird: 200,
    });
  }

  async startRace(race: Race): Promise<void> {
    if (!this.isStaffPanel()) return;
    await firstValueFrom(this.http.post(`/api/v1/races/${race.id}/start`, {}));
    await this.data.loadAll();
    this.snack.open('Carrera iniciada y cerrada a nuevas inscripciones', 'OK', { duration: 2500 });
  }

  async toggleVisibility(race: Race): Promise<void> {
    if (!this.isStaffPanel()) return;
    await firstValueFrom(
      this.http.patch(`/api/v1/races/${race.id}/visibility`, {
        visibleInMarketplace: !race.visibleInMarketplace,
      }),
    );
    await this.data.loadAll();
    this.snack.open(
      race.visibleInMarketplace ? 'Carrera oculta para usuarios' : 'Carrera visible para usuarios',
      'OK',
      { duration: 2600 },
    );
  }

  async register(race: Race): Promise<void> {
    const horseId = this.selectedHorseByRace()[race.id];
    if (!horseId) return;
    await firstValueFrom(this.http.post(`/api/v1/races/${race.id}/registrations`, { horseId }));
    await this.data.loadAll();
    this.snack.open('Caballo inscrito en la carrera', 'OK', { duration: 2500 });
  }

  async saveResult(race: Race): Promise<void> {
    if (!this.isStaffPanel()) return;
    const pod = this.podiumFor(race.id);
    if (!pod.first) {
      this.snack.open('Selecciona el 1er lugar para guardar resultados.', 'OK', { duration: 3000 });
      return;
    }
    await firstValueFrom(
      this.http.post(`/api/v1/races/${race.id}/results`, {
        firstHorseId: pod.first,
        secondHorseId: pod.second,
        thirdHorseId: pod.third,
      }),
    );
    await this.data.loadAll();
    this.snack.open('Resultados de carrera guardados', 'OK', { duration: 2600 });
  }
}
