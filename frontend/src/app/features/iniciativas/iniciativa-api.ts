import { inject, Service } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_BASE_URL } from '../../core/api.config';
import { Iniciativa, IniciativaPage, IniciativaPayload } from './iniciativa.model';

@Service()
export class IniciativaApi {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${API_BASE_URL}/api/iniciativa`;

  getIniciativas(): Observable<Iniciativa[]> {
    return this.http.get<Iniciativa[]>(`${this.baseUrl}/`);
  }

  getIniciativasPaginadas(page: number, size: number, sort = 'id,asc'): Observable<IniciativaPage> {
    const params = { page: page.toString(), size: size.toString(), sort };
    return this.http.get<IniciativaPage>(`${this.baseUrl}/paginado`, { params });
  }

  getIniciativa(id: number): Observable<Iniciativa> {
    return this.http.get<Iniciativa>(`${this.baseUrl}/${id}`);
  }

  create(iniciativa: IniciativaPayload): Observable<Iniciativa> {
    return this.http.post<Iniciativa>(`${this.baseUrl}/`, iniciativa);
  }

  update(id: number, iniciativa: IniciativaPayload): Observable<Iniciativa> {
    return this.http.put<Iniciativa>(`${this.baseUrl}/${id}`, iniciativa);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
