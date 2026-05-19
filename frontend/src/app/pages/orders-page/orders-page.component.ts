import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, computed, inject } from '@angular/core';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { DataStoreService } from '../../core/data-store.service';

@Component({
  selector: 'app-orders-page',
  standalone: true,
  imports: [MatCardModule, MatIconModule, DecimalPipe, DatePipe],
  templateUrl: './orders-page.component.html',
  styleUrl: './orders-page.component.scss',
})
export class OrdersPageComponent {
  readonly data = inject(DataStoreService);
  readonly orders = computed(() =>
    [...this.data.sales()].sort((a, b) => new Date(b.saleDate).getTime() - new Date(a.saleDate).getTime()),
  );
}
