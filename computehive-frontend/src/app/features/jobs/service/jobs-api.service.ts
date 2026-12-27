import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { API_BASE_URL, API_ENDPOINTS } from '../../../core/http/api.config';
import { Job, SubmitJobRequest } from '../model/job.model';
@Injectable({ providedIn: 'root' })
export class JobsApiService {
  private readonly http = inject(HttpClient); private readonly url = `${API_BASE_URL}${API_ENDPOINTS.jobs}`;
  getAll() { return this.http.get<Job[]>(this.url, { withCredentials: true }); }
  getById(id: string) { return this.http.get<Job>(`${this.url}/${encodeURIComponent(id)}`, { withCredentials: true }); }
  submit(request: SubmitJobRequest) { return this.http.post<Job>(this.url, request, { withCredentials: true }); }
  cancel(id: string) { return this.http.delete<Job>(`${this.url}/${encodeURIComponent(id)}`, { withCredentials: true }); }
  downloadResult(id: string) { return this.http.get(`${this.url}/${encodeURIComponent(id)}/result`, { responseType: 'blob', observe: 'response', withCredentials: true }); }
}
