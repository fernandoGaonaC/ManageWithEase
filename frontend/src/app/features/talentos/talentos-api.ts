import { inject, Service } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_BASE_URL } from '../../core/api.config';
import { Talento } from './talento.model';

@Service()
export class TalentoApi {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${API_BASE_URL}/api/talentos`;

  getTalentos(): Observable<Talento[]> {
    return this.http.get<Talento[]>(`${this.baseUrl}/`);
  }

  getTalento(usuario: string): Observable<Talento> {
    return this.http.get<Talento>(`${this.baseUrl}/${usuario}`);
  }

  create(talento: Talento): Observable<Talento> {
    return this.http.post<Talento>(`${this.baseUrl}/`, talento);
  }

  update(usuario: string, talento: Talento): Observable<Talento> {
    return this.http.put<Talento>(`${this.baseUrl}/${usuario}`, talento);
  }

  delete(usuario: string): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${usuario}`);
  }
}
