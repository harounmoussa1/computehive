import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { API_BASE_URL, API_ENDPOINTS } from '../../../core/http/api.config';
import { Usage } from '../model/quota.model';
@Injectable({ providedIn: 'root' })
export class QuotasApiService {
  private readonly http = inject(HttpClient); private readonly url = `${API_BASE_URL}${API_ENDPOINTS.quotas}`;
  getMyUsage() { return this.http.get<Usage>(`${this.url}/me`, { withCredentials: true }); }
  getRanking() { return this.http.get<Usage[]>(this.url, { withCredentials: true }); }
}
