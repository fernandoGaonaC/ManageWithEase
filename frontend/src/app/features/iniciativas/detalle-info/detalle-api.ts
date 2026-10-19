import { HttpClient } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { Observable } from 'rxjs';
import { API_BASE_URL } from '../../../core/api.config';
import { Detalle, DetallePayload } from './detalle.model';

@Service()
export class DetalleApi {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${API_BASE_URL}/api/detalle`;

  getDetalles(idIniciativa: number): Observable<Detalle[]> {
    return this.http.get<Detalle[]>(`${this.baseUrl}/iniciativa/${idIniciativa}`);
  }

  getDetalle(id: number): Observable<Detalle> {
    return this.http.get<Detalle>(`${this.baseUrl}/${id}`);
  }

  getDetallesPorTalento(usuario: string): Observable<Detalle[]> {
    return this.http.get<Detalle[]>(`${this.baseUrl}/conteo/${encodeURIComponent(usuario)}`);
  }

  create(detalle: DetallePayload): Observable<Detalle> {
    return this.http.post<Detalle>(`${this.baseUrl}/`, detalle);
  }

  update(id: number, detalle: DetallePayload): Observable<Detalle> {
    return this.http.put<Detalle>(`${this.baseUrl}/${id}`, detalle);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
