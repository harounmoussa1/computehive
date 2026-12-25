import { Injectable, inject, signal } from '@angular/core';
import { finalize } from 'rxjs';
import { UsersApiService } from './service/users-api.service';
import { AdminUser, AccountAction } from './model/user.model';
import { httpErrorMessage } from '../../shared/utils/http-error';
@Injectable({ providedIn: 'root' })
export class UsersUiModuleService {
  private readonly api = inject(UsersApiService); readonly items = signal<AdminUser[]>([]);
  readonly loading = signal(false); readonly error = signal<string | null>(null); readonly actionLoading = signal<string | null>(null);
  load(): void { this.loading.set(true); this.error.set(null); this.api.getAll().pipe(finalize(() => this.loading.set(false))).subscribe({ next: v => this.items.set(v), error: e => this.error.set(httpErrorMessage(e, 'Impossible de charger les utilisateurs.')) }); }
  changeStatus(user: AdminUser, action: AccountAction): void { this.actionLoading.set(user.id); this.api.changeStatus(user.id, action).pipe(finalize(() => this.actionLoading.set(null))).subscribe({ next: updated => this.items.update(items => items.map(x => x.id === updated.id ? updated : x)), error: e => this.error.set(httpErrorMessage(e, 'Modification du compte impossible.')) }); }
  setDiagnostics(user: AdminUser, allowed: boolean): void { this.actionLoading.set(user.id); this.api.setDiagnostics(user.id, allowed).pipe(finalize(() => this.actionLoading.set(null))).subscribe({ next: updated => this.items.update(items => items.map(x => x.id === updated.id ? updated : x)), error: e => this.error.set(httpErrorMessage(e, 'Modification des diagnostics impossible.')) }); }
}
