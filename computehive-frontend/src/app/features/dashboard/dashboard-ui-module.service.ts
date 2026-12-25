import { Injectable, inject, signal } from '@angular/core';
import { finalize, Observable } from 'rxjs';
import { DashboardApiService } from './service/dashboard-api.service';
import { DashboardSnapshot, MemberDashboardSnapshot } from './model/dashboard.model';
import { AuthUiModuleService } from '../auth/auth-ui-module.service';
import { httpErrorMessage } from '../../shared/utils/http-error';
@Injectable({ providedIn: 'root' })
export class DashboardUiModuleService {
  private readonly api = inject(DashboardApiService); private readonly auth = inject(AuthUiModuleService);
  readonly snapshot = signal<DashboardSnapshot | MemberDashboardSnapshot | null>(null);
  readonly loading = signal(false); readonly error = signal<string | null>(null);
  readonly sections = [
    { title: 'Users', description: 'Administration des comptes et accès.', route: '/users', code: 'USR', admin: true },
    { title: 'Jobs', description: 'Soumission et suivi des calculs.', route: '/jobs', code: 'JOB' },
    { title: 'Machines', description: 'État des ressources de calcul.', route: '/machines', code: 'CPU' },
    { title: 'Files', description: 'Bibliothèque de code et datasets.', route: '/files', code: 'FIL' },
    { title: 'Quotas', description: 'Consommation CPU et GPU.', route: '/quotas', code: 'QUO' },
    { title: 'Diagnostics', description: 'Diagnostic des jobs en échec.', route: '/diagnostics', code: 'DIA' },
    { title: 'Scheduling', description: 'Historique des tentatives d’exécution.', route: '/scheduling', code: 'SCH' }
  ];
  load(): void {
    this.loading.set(true); this.error.set(null);
    const request: Observable<DashboardSnapshot | MemberDashboardSnapshot> = this.auth.isAdmin()
      ? this.api.adminSnapshot()
      : this.api.memberSnapshot();
    request.pipe(finalize(() => this.loading.set(false))).subscribe({
      next: value => this.snapshot.set(value), error: e => this.error.set(httpErrorMessage(e, 'Impossible de charger le tableau de bord.'))
    });
  }
  isAdminSnapshot(value: DashboardSnapshot | MemberDashboardSnapshot): value is DashboardSnapshot { return 'machines' in value; }
}
