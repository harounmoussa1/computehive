import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, switchMap } from 'rxjs';
import { API_BASE_URL, API_ENDPOINTS } from '../../../core/http/api.config';
import { AuthResponse, CsrfResponse, LoginRequest, RegisterRequest } from '../model/auth.model';
import { User } from '../model/user.model';

@Injectable({ providedIn: 'root' })
export class AuthApiService {
  private readonly http = inject(HttpClient);
  private readonly url = `${API_BASE_URL}${API_ENDPOINTS.auth}`;

  initializeCsrf(): Observable<CsrfResponse> {
    return this.http.get<CsrfResponse>(`${this.url}/csrf`, { withCredentials: true });
  }
  login(data: LoginRequest): Observable<AuthResponse> {
    return this.initializeCsrf().pipe(switchMap(() =>
      this.http.post<AuthResponse>(`${this.url}/login`, data, { withCredentials: true })
    ));
  }
  register(data: RegisterRequest): Observable<AuthResponse> {
    return this.initializeCsrf().pipe(switchMap(() =>
      this.http.post<AuthResponse>(`${this.url}/signup`, data, { withCredentials: true })
    ));
  }
  getCurrentUser(): Observable<User> {
    return this.http.get<User>(`${this.url}/me`, { withCredentials: true });
  }
  logout(): Observable<{ message: string }> {
    return this.initializeCsrf().pipe(switchMap(() =>
      this.http.post<{ message: string }>(`${this.url}/logout`, {}, { withCredentials: true })
    ));
  }
}
