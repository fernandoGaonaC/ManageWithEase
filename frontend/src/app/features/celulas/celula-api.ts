import { inject, Service } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_BASE_URL } from '../../core/api.config';
import { Celula, CelulaPage, CelulaPayload, ConteoCelula } from './celula.model';

@Service()
export class CelulaApi {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${API_BASE_URL}/api/celula`;
  private readonly estadistica=`${API_BASE_URL}/api/talentoCel/conteo/`;

  getCelulas(): Observable<Celula[]> {
    return this.http.get<Celula[]>(`${this.baseUrl}/`);
  }

  getCelulasPaginadas(page: number, size: number, sort = 'id_celula,asc'): Observable<CelulaPage> {
    const params = { page: page.toString(), size: size.toString(), sort };
    return this.http.get<CelulaPage>(`${this.baseUrl}/paginado`, { params });
  }

  getCelula(id: number): Observable<Celula> {
    return this.http.get<Celula>(`${this.baseUrl}/${id}`);
  }

  create(celula: CelulaPayload): Observable<Celula> {
    return this.http.post<Celula>(`${this.baseUrl}/`, celula);
  }

  update(id: number, celula: CelulaPayload): Observable<Celula> {
    return this.http.put<Celula>(`${this.baseUrl}/${id}`, celula);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
  getConteo(): Observable<ConteoCelula[]> {
    return this.http.get<ConteoCelula[]>(this.estadistica);
  }
}
