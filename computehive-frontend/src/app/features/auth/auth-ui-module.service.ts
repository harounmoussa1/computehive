import { Injectable, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, catchError, finalize, map, of, tap } from 'rxjs';
import { AuthApiService } from './service/auth-api.service';
import { LoginRequest, RegisterRequest } from './model/auth.model';
import { User } from './model/user.model';

@Injectable({ providedIn: 'root' })
export class AuthUiModuleService {
  private readonly api = inject(AuthApiService);
  private readonly router = inject(Router);
  readonly currentUser = signal<User | null>(null);
  readonly authenticated = signal(false);
  readonly loading = signal(false);

  login(data: LoginRequest): Observable<User> {
    this.loading.set(true);
    return this.api.login(data).pipe(
      map(response => response.user),
      tap(user => this.setUser(user)),
      finalize(() => this.loading.set(false))
    );
  }
  register(data: RegisterRequest): Observable<AuthResponseShape> {
    this.loading.set(true);
    return this.api.register(data).pipe(finalize(() => this.loading.set(false)));
  }
  restoreSession(): Observable<User | null> {
    if (this.authenticated() && this.currentUser()) return of(this.currentUser());
    return this.api.getCurrentUser().pipe(
      tap(user => this.setUser(user)),
      map(user => user),
      catchError(() => { this.clearUser(); return of(null); })
    );
  }
  logout(): Observable<void> {
    this.loading.set(true);
    return this.api.logout().pipe(
      tap(() => { this.clearUser(); void this.router.navigate(['/auth/login']); }),
      map(() => undefined),
      catchError(error => { this.clearUser(); void this.router.navigate(['/auth/login']); throw error; }),
      finalize(() => this.loading.set(false))
    );
  }
  isAdmin(): boolean { return this.currentUser()?.role === 'ADMIN'; }
  private setUser(user: User): void { this.currentUser.set(user); this.authenticated.set(true); }
  private clearUser(): void { this.currentUser.set(null); this.authenticated.set(false); }
}
interface AuthResponseShape { message: string; user: User; }
