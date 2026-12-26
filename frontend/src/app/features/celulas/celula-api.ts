import { inject, Service } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_BASE_URL } from '../../core/api.config';
import { Celula, CelulaFiltros, CelulaPage, CelulaPayload, ConteoCelula } from './celula.model';

@Service()
export class CelulaApi {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${API_BASE_URL}/api/celula`;
  private readonly estadistica = `${API_BASE_URL}/api/talentoCel/conteo/`;

  getCelulas(): Observable<Celula[]> {
    return this.http.get<Celula[]>(`${this.baseUrl}/`);
  }

  getCelulasPaginadas(
    page: number,
    size: number,
    sort = 'id_celula,asc',
    filtros?: CelulaFiltros,
  ): Observable<CelulaPage> {
    let params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString())
      .set('sort', sort);

    const q = filtros?.q?.trim();
    if (q) {
      params = params.set('q', q);
    }
    if (filtros?.tribu != null) {
      params = params.set('tribu', filtros.tribu.toString());
    }
    if (filtros?.lider != null) {
      params = params.set('lider', filtros.lider.toString());
    }
    if (filtros?.talentoRequeridoMin != null) {
      params = params.set('talentoRequeridoMin', filtros.talentoRequeridoMin.toString());
    }
    if (filtros?.talentoRequeridoMax != null) {
      params = params.set('talentoRequeridoMax', filtros.talentoRequeridoMax.toString());
    }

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
