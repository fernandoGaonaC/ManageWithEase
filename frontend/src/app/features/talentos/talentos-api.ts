import { inject, Service } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_BASE_URL } from '../../core/api.config';
import { Talento, TalentoPage, TalentoPayload } from './talento.model';

@Service()
export class TalentoApi {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${API_BASE_URL}/api/talentos`;

  getTalentos(): Observable<Talento[]> {
    return this.http.get<Talento[]>(`${this.baseUrl}/`);
  }

  getTalentosPaginados(page: number, size: number, sort = 'id,asc'): Observable<TalentoPage> {
    const params = { page: page.toString(), size: size.toString(), sort };
    return this.http.get<TalentoPage>(`${this.baseUrl}/paginado`, { params });
  }

  getTalento(id: number): Observable<Talento> {
    return this.http.get<Talento>(`${this.baseUrl}/${id}`);
  }

  create(talento: TalentoPayload): Observable<Talento> {
    return this.http.post<Talento>(`${this.baseUrl}/`, talento);
  }

  update(id: number, talento: TalentoPayload): Observable<Talento> {
    return this.http.put<Talento>(`${this.baseUrl}/${id}`, talento);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
  getRoles(): Observable<string[]> {
    return this.http.get<string[]>(`${this.baseUrl}/rol`);
  }
  getCargos(): Observable<string[]> {
    return this.http.get<string[]>(`${this.baseUrl}/cargo`);
  }
}
