import { HttpClient } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { Observable } from 'rxjs';
import { API_BASE_URL } from '../../core/api.config';
import { TribuFacilitador, TribuFacilitadorPayload } from './tribu-facilitador.model';

@Service()
export class TribuFacilitadorApi {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${API_BASE_URL}/api/tribu-facilitador`;

  getAll(): Observable<TribuFacilitador[]> {
    return this.http.get<TribuFacilitador[]>(`${this.baseUrl}/`);
  }

  getById(id: number): Observable<TribuFacilitador> {
    return this.http.get<TribuFacilitador>(`${this.baseUrl}/${id}`);
  }

  create(payload: TribuFacilitadorPayload): Observable<TribuFacilitador> {
    return this.http.post<TribuFacilitador>(`${this.baseUrl}/`, payload);
  }

  update(id: number, payload: TribuFacilitadorPayload): Observable<TribuFacilitador> {
    return this.http.put<TribuFacilitador>(`${this.baseUrl}/${id}`, payload);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
