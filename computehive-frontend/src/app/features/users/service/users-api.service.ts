import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_BASE_URL, API_ENDPOINTS } from '../../../core/http/api.config';
import { AdminUser, AccountAction } from '../model/user.model';
@Injectable({ providedIn: 'root' })
export class UsersApiService {
  private readonly http = inject(HttpClient); private readonly url = `${API_BASE_URL}${API_ENDPOINTS.users}`;
  getAll(status?: string): Observable<AdminUser[]> { return this.http.get<AdminUser[]>(this.url, { params: status ? { status } : {}, withCredentials: true }); }
  changeStatus(id: string, action: AccountAction) { return this.http.patch<AdminUser>(`${this.url}/${encodeURIComponent(id)}/status`, { action }, { withCredentials: true }); }
  setDiagnostics(id: string, allowed: boolean) { return this.http.patch<AdminUser>(`${this.url}/${encodeURIComponent(id)}/diagnostics`, { allowed }, { withCredentials: true }); }
}
