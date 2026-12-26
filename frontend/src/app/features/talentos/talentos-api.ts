import { inject, Service } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_BASE_URL } from '../../core/api.config';
import { Talento, TalentoPage, TalentoPayload, TalentoFiltros } from './talento.model';

@Service()
export class TalentoApi {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${API_BASE_URL}/api/talentos`;

  getTalentos(): Observable<Talento[]> {
    return this.http.get<Talento[]>(`${this.baseUrl}/`);
  }

  getTalentosPaginados(
    page: number,
    size: number,
    sort = 'id,asc',
    filtros?: TalentoFiltros,
  ): Observable<TalentoPage> {
    let params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString())
      .set('sort', sort);

    const q = filtros?.q?.trim();
    if (q) {
      params = params.set('q', q);
    }
    if (filtros?.empresa) {
      params = params.set('empresa', filtros.empresa);
    }
    if (filtros?.cargo) {
      params = params.set('cargo', filtros.cargo);
    }
    if (filtros?.rol) {
      params = params.set('rol', filtros.rol);
    }
    if (filtros?.ocupacionMin != null) {
      params = params.set('ocupacionMin', filtros.ocupacionMin.toString());
    }
    if (filtros?.ocupacionMax != null) {
      params = params.set('ocupacionMax', filtros.ocupacionMax.toString());
    }

    return this.http.get<TalentoPage>(`${this.baseUrl}/paginado`, { params });
  }

  getEmpresasFiltro(): Observable<string[]> {
    return this.http.get<string[]>(`${this.baseUrl}/filtros/empresas`);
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
