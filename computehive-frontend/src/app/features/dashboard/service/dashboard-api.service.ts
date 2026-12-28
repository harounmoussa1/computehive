import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { API_BASE_URL, API_ENDPOINTS } from '../../../core/http/api.config';
import { DashboardSnapshot, JobDetails, MemberDashboardSnapshot } from '../model/dashboard.model';
@Injectable({ providedIn: 'root' })
export class DashboardApiService {
  private readonly http = inject(HttpClient); private readonly url = `${API_BASE_URL}${API_ENDPOINTS.dashboard}`;
  adminSnapshot() { return this.http.get<DashboardSnapshot>(this.url, { withCredentials: true }); }
  memberSnapshot() { return this.http.get<MemberDashboardSnapshot>(`${this.url}/me`, { withCredentials: true }); }
  adminJob(id: string) { return this.http.get<JobDetails>(`${this.url}/jobs/${encodeURIComponent(id)}`, { withCredentials: true }); }
  memberJob(id: string) { return this.http.get<JobDetails>(`${this.url}/me/jobs/${encodeURIComponent(id)}`, { withCredentials: true }); }
  usageHistory(admin: boolean, days: number) {
    return this.http.get<import('../model/dashboard.model').UsageEvent[]>(`${this.url}${admin ? '' : '/me'}/usage-history`, { withCredentials: true, params: { days } });
  }
}
