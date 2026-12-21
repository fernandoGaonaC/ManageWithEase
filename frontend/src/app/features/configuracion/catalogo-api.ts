import { inject, Service } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_BASE_URL } from '../../core/api.config';
import { CatalogoOpcion, CatalogoPayload, TipoCatalogo } from './catalogo.model';

@Service()
export class CatalogoApi {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${API_BASE_URL}/api/catalogos`;

  listar(tipo: TipoCatalogo): Observable<CatalogoOpcion[]> {
    return this.http.get<CatalogoOpcion[]>(this.baseUrl, { params: { tipo } });
  }

  create(payload: CatalogoPayload): Observable<CatalogoOpcion> {
    return this.http.post<CatalogoOpcion>(this.baseUrl, payload);
  }

  update(id: number, payload: CatalogoPayload): Observable<CatalogoOpcion> {
    return this.http.put<CatalogoOpcion>(`${this.baseUrl}/${id}`, payload);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
