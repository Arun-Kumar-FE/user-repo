import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { ActivationRequest, ActivationResult, Dashboard } from './models';

/** Single entry point for HTTP. Relative URLs; `ng serve` proxies /api to the Spring Boot backend. */
@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);
  private readonly base = '/api/v1';

  getDashboard(): Observable<Dashboard> {
    return this.http.get<Dashboard>(`${this.base}/dashboard`);
  }

  activate(request: ActivationRequest): Observable<ActivationResult> {
    return this.http.post<ActivationResult>(`${this.base}/activations`, request);
  }
}
