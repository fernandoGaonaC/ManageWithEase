import { inject, Service } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_BASE_URL } from '../../core/api.config';
import { KpiCardItem } from '../../shared/kpi-card/kpi-card';

@Service()
export class DashboardApi {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${API_BASE_URL}/api/kpi`;

  getKpis(): Observable<KpiCardItem[]> {
    return this.http.get<KpiCardItem[]>(`${this.baseUrl}/`);
  }
}
