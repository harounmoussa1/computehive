import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { API_BASE_URL, API_ENDPOINTS } from '../../../core/http/api.config';
import { Diagnosis } from '../model/diagnostic.model';
@Injectable({ providedIn: 'root' })
export class DiagnosticsApiService {
  private readonly http = inject(HttpClient); private readonly url = `${API_BASE_URL}${API_ENDPOINTS.diagnostics}`;
  getForJob(jobId: string) { return this.http.get<Diagnosis>(`${this.url}/${encodeURIComponent(jobId)}`, { withCredentials: true }); }
  retry(jobId: string) { return this.http.post<Diagnosis>(`${this.url}/${encodeURIComponent(jobId)}/retry`, {}, { withCredentials: true }); }
}
