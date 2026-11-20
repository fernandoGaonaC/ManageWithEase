import { Component, OnInit, inject, signal } from '@angular/core';
import { MatIconModule } from '@angular/material/icon';
import { KpiCard, KpiCardItem } from '../../shared/kpi-card/kpi-card';
import { DashboardApi } from './dashboard-api';

@Component({
  selector: 'app-dashboard',
  imports: [MatIconModule, KpiCard],
  styleUrl: './dashboard.css',
  templateUrl: './dashboard.html',
})
export class Dashboard implements OnInit {
  private readonly api = inject(DashboardApi);

  readonly kpis = signal<KpiCardItem[]>([]);
  readonly loading = signal(false);
  readonly error = signal<string | null>(null);

  ngOnInit(): void {
    this.loadDashboard();
  }

  loadDashboard(): void {
    this.loading.set(true);
    this.error.set(null);

    this.api.getKpis().subscribe({
      next: (data) => {
        this.kpis.set(data);
        this.loading.set(false);
      },
      error: () => {
        this.error.set('No se pudieron cargar los indicadores administrativos.');
        this.loading.set(false);
      },
    });
  }
}
