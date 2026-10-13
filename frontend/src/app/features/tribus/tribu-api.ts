import { inject, Service } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
@Service()
export class TribuApi {
private http= inject(HttpClient);
private apiUrl="https://literate-carnival-r499vqw4gx4xcxvpp-8080.app.github.dev/api/tribu/";

getTribus():Observable<any[]>{
    return this.http.get<any[]>(this.apiUrl);
}
}
