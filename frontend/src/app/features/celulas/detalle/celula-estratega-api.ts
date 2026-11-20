import { HttpClient } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { Observable } from 'rxjs';
import { API_BASE_URL } from '../../../core/api.config';
import { CelulaEstratega, CelulaEstrategaPayload } from './celula-estratega.model';

@Service()
export class CelulaEstrategaApi {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${API_BASE_URL}/api/celula-estratega`;

  getAll(): Observable<CelulaEstratega[]> {
    return this.http.get<CelulaEstratega[]>(`${this.baseUrl}/`);
  }

  getById(id: number): Observable<CelulaEstratega> {
    return this.http.get<CelulaEstratega>(`${this.baseUrl}/${id}`);
  }

  create(payload: CelulaEstrategaPayload): Observable<CelulaEstratega> {
    return this.http.post<CelulaEstratega>(`${this.baseUrl}/`, payload);
  }

  update(id: number, payload: CelulaEstrategaPayload): Observable<CelulaEstratega> {
    return this.http.put<CelulaEstratega>(`${this.baseUrl}/${id}`, payload);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
