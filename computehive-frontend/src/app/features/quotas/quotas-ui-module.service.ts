import { Injectable, inject, signal } from '@angular/core';
import { finalize, Observable } from 'rxjs';
import { QuotasApiService } from './service/quotas-api.service';
import { Usage } from './model/quota.model';
import { AuthUiModuleService } from '../auth/auth-ui-module.service';
import { httpErrorMessage } from '../../shared/utils/http-error';
@Injectable({ providedIn: 'root' })
export class QuotasUiModuleService {
  private readonly api = inject(QuotasApiService); private readonly auth = inject(AuthUiModuleService);
  readonly items = signal<Usage[]>([]); readonly mine = signal<Usage | null>(null); readonly loading = signal(false); readonly error = signal<string | null>(null);
  load(): void { this.loading.set(true); this.error.set(null); const req: Observable<Usage[] | Usage> = this.auth.isAdmin() ? this.api.getRanking() : this.api.getMyUsage(); req.pipe(finalize(() => this.loading.set(false))).subscribe({ next: v => { if (Array.isArray(v)) { this.items.set(v); this.mine.set(null); } else { this.mine.set(v); this.items.set([v]); } }, error: e => this.error.set(httpErrorMessage(e, 'Impossible de charger les quotas.')) }); }
}
