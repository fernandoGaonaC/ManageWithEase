import { inject, Service } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_BASE_URL } from '../../core/api.config';
import { Tribu, TribuPayload } from './tribu.model';

@Service()
export class TribuApi {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${API_BASE_URL}/api/tribu`;

  getTribus(): Observable<Tribu[]> {
    return this.http.get<Tribu[]>(`${this.baseUrl}/`);
  }

  getTribu(id: number): Observable<Tribu> {
    return this.http.get<Tribu>(`${this.baseUrl}/${id}`);
  }

  create(tribu: TribuPayload): Observable<Tribu> {
    return this.http.post<Tribu>(`${this.baseUrl}/`, tribu);
  }

  update(id: number, tribu: TribuPayload): Observable<Tribu> {
    return this.http.put<Tribu>(`${this.baseUrl}/${id}`, tribu);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
