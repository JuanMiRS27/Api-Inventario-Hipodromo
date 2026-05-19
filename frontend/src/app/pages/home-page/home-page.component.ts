import { DecimalPipe, DatePipe } from '@angular/common';
import { Component, computed, inject } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatChipsModule } from '@angular/material/chips';
import { MatIconModule } from '@angular/material/icon';
import { horseCatalogPhotoUrl } from '../../core/horse-catalog-photo';
import { DataStoreService } from '../../core/data-store.service';
import { RecentService } from '../../core/recent.service';
import { SecureImgComponent } from '../../shared/secure-img.component';

@Component({
  selector: 'app-home-page',
  standalone: true,
  imports: [
    RouterLink,
    MatButtonModule,
    MatCardModule,
    MatChipsModule,
    MatIconModule,
    DecimalPipe,
    DatePipe,
    SecureImgComponent,
  ],
  templateUrl: './home-page.component.html',
  styleUrl: './home-page.component.scss',
})
export class HomePageComponent {
  readonly data = inject(DataStoreService);
  readonly recent = inject(RecentService);
  private readonly router = inject(Router);
  readonly horsePhotoUrl = horseCatalogPhotoUrl;

  readonly statCards = computed(() => {
    const h = this.data.horses().length;
    const p = this.data.products().length;
    const cats = new Set(this.data.products().map((x) => x.category)).size;
    return [
      { icon: 'horseshoe', isHorse: true, value: String(h), label: 'Ejemplares en catálogo' },
      { icon: 'inventory_2', value: String(p), label: 'Productos activos' },
      { icon: 'category', value: String(cats), label: 'Categorías de tienda' },
    ];
  });

  readonly productCategories = computed(() =>
    [...new Set(this.data.products().map((x) => x.category))].sort((a, b) => a.localeCompare(b)),
  );

  readonly distanceBreakdown = computed(() => {
    const horses = this.data.horses();
    const labels = ['CORTAS', 'MILLAS', 'MEDIAS', 'LARGAS'] as const;
    return labels.map((label) => ({
      label,
      count: horses.filter((x) => x.preferredDistance === label).length,
    }));
  });

  readonly featuredHorses = computed(() => this.data.horses().slice(0, 6));

  readonly featuredProducts = computed(() => this.data.products().slice(0, 6));

  readonly ownedHorsePreview = computed(() => this.data.ownedHorses().slice(0, 8));

  readonly openRaceCount = computed(() => this.data.races().filter((r) => r.status === 'OPEN').length);
  readonly finishedRaceCount = computed(() => this.data.races().filter((r) => r.status === 'FINISHED').length);

  goTo(path: 'ejemplares' | 'carreras'): void {
    void this.router.navigate(['/app', path]);
  }
}
