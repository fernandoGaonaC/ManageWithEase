import { inject, Service } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_BASE_URL } from '../../core/api.config';


@Service()
export class SeguimientoApi {
    private readonly http = inject(HttpClient);
    private readonly baseUrl = `${API_BASE_URL}/api/talentos/seguimiento`;

    getTalentosSeguimiento(page: number, size: number, sort: string): Observable<any> {
        const params = { page: page.toString(), size: size.toString(), sort };
        return this.http.get<any>(this.baseUrl, { params });
    }
}



