import { HttpClient } from "@angular/common/http";
import { inject, Service } from "@angular/core";
import { Observable } from "rxjs";
import { API_BASE_URL } from "../../../core/api.config";

@Service()
export class RolApi {
private readonly http=inject(HttpClient);
private readonly baseUrl = `${API_BASE_URL}/api/talentoCel/rolCelula`;

  getRoles():Observable<string[]> {
    return this.http.get<string[]>(this.baseUrl)  ;  
  }    
}