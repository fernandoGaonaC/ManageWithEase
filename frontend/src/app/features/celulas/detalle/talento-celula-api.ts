import { HttpClient } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { Observable } from 'rxjs';
import { API_BASE_URL } from '../../../core/api.config';
import { TalentoCelula, TalentoCelulaPayload } from './talento-celula.model';

@Service()
export class TalentoCelulaApi {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${API_BASE_URL}/api/talentoCel`;

  getTalentosByCelula(idCelula: number): Observable<TalentoCelula[]> {
    return this.http.get<TalentoCelula[]>(`${this.baseUrl}/celula/${idCelula}`);
  }

  getAll(): Observable<TalentoCelula[]> {
    return this.http.get<TalentoCelula[]>(`${this.baseUrl}/`);
  }

  getById(id: number): Observable<TalentoCelula> {
    return this.http.get<TalentoCelula>(`${this.baseUrl}/${id}`);
  }

  create(payload: TalentoCelulaPayload): Observable<TalentoCelula> {
    return this.http.post<TalentoCelula>(`${this.baseUrl}/`, payload);
  }

  update(id: number, payload: TalentoCelulaPayload): Observable<TalentoCelula> {
    return this.http.put<TalentoCelula>(`${this.baseUrl}/${id}`, payload);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}