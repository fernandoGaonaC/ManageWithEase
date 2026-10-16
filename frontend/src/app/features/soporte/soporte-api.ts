import { inject, Service } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_BASE_URL } from '../../core/api.config';
import { Soporte, SoportePayload } from './soporte.model';

@Service()
export class SoporteApi {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${API_BASE_URL}/api/soporte`;

  getSoportes(): Observable<Soporte[]> {
    return this.http.get<Soporte[]>(`${this.baseUrl}/`);
  }

  getSoporte(id: number): Observable<Soporte> {
    return this.http.get<Soporte>(`${this.baseUrl}/${id}`);
  }

  create(soporte: SoportePayload): Observable<Soporte> {
    return this.http.post<Soporte>(`${this.baseUrl}/`, soporte);
  }

  update(id: number, soporte: SoportePayload): Observable<Soporte> {
    return this.http.put<Soporte>(`${this.baseUrl}/${id}`, soporte);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
