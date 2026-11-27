import { Component, OnInit, inject, signal } from '@angular/core';
import { MatIconModule } from '@angular/material/icon';
import { KpiCard, KpiCardItem } from '../../shared/kpi-card/kpi-card';
import { OcupacionEmpresaChart } from './chart/ocupacion-empresa-chart/ocupacion-empresa-chart';
import { DashboardApi } from './dashboard-api';
import { OcupacionEmpresaResumen } from './ocupacion-empresa.model';

@Component({
  selector: 'app-dashboard',
  imports: [MatIconModule, KpiCard, OcupacionEmpresaChart],
  styleUrl: './dashboard.css',
  templateUrl: './dashboard.html',
})
export class Dashboard implements OnInit {
  private readonly api = inject(DashboardApi);

  readonly kpis = signal<KpiCardItem[]>([]);
  readonly loading = signal(false);
  readonly error = signal<string | null>(null);

  readonly ocupacionEmpresa = signal<OcupacionEmpresaResumen | null>(null);
  readonly loadingOcupacion = signal(false);
  readonly errorOcupacion = signal<string | null>(null);

  ngOnInit(): void {
    this.loadDashboard();
    this.loadOcupacionEmpresa();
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

  loadOcupacionEmpresa(): void {
    this.loadingOcupacion.set(true);
    this.errorOcupacion.set(null);

    this.api.getOcupacionEmpresa().subscribe({
      next: (data) => {
        this.ocupacionEmpresa.set(data);
        this.loadingOcupacion.set(false);
      },
      error: () => {
        this.errorOcupacion.set('No se pudo cargar la ocupación de talento por empresa.');
        this.loadingOcupacion.set(false);
      },
    });
  }
}
