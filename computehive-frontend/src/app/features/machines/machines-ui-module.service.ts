import { Injectable, inject, signal } from '@angular/core';
import { finalize } from 'rxjs';
import { MachinesApiService } from './service/machines-api.service';
import { Machine } from './model/machine.model';
import { AuthUiModuleService } from '../auth/auth-ui-module.service';
import { httpErrorMessage } from '../../shared/utils/http-error';
@Injectable({ providedIn: 'root' })
export class MachinesUiModuleService {
  private readonly api = inject(MachinesApiService); private readonly auth = inject(AuthUiModuleService);
  readonly items = signal<Machine[]>([]); readonly loading = signal(false); readonly error = signal<string | null>(null);
  load(): void { this.loading.set(true); this.error.set(null); const req = this.auth.isAdmin() ? this.api.getAll() : this.api.getAvailable(); req.pipe(finalize(() => this.loading.set(false))).subscribe({ next: v => this.items.set(v), error: e => this.error.set(httpErrorMessage(e, 'Impossible de charger les machines.')) }); }
}
