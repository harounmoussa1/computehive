import { Injectable, inject, signal } from '@angular/core';
import { forkJoin, of, Observable } from 'rxjs';
import { catchError, finalize } from 'rxjs/operators';
import { SchedulingApiService } from './service/scheduling-api.service';
import { Assignment } from './model/assignment.model';
import { DashboardSnapshot, JobDetails, MemberDashboardSnapshot } from '../dashboard/model/dashboard.model';
import { DashboardApiService } from '../dashboard/service/dashboard-api.service';
import { AuthUiModuleService } from '../auth/auth-ui-module.service';
import { httpErrorMessage } from '../../shared/utils/http-error';
@Injectable({ providedIn: 'root' })
export class SchedulingUiModuleService {
  private readonly api = inject(SchedulingApiService); private readonly dashboard = inject(DashboardApiService); private readonly auth = inject(AuthUiModuleService);
  readonly items = signal<Assignment[]>([]); readonly loading = signal(false); readonly error = signal<string | null>(null);
  load(): void {
    this.loading.set(true); this.error.set(null);
    const snapshot: Observable<DashboardSnapshot | MemberDashboardSnapshot> = this.auth.isAdmin()
      ? this.dashboard.adminSnapshot()
      : this.dashboard.memberSnapshot();
    snapshot.subscribe({ next: data => {
      const requests: Observable<JobDetails | null>[] = data.jobs.map(job =>
        this.api.jobDetails(job.id).pipe(catchError(() => of(null)))
      );
      if (!requests.length) { this.items.set([]); this.loading.set(false); return; }
      forkJoin(requests).pipe(finalize(() => this.loading.set(false))).subscribe({
        next: (details: (JobDetails | null)[]) => this.items.set(details.flatMap(d => d?.attempts ?? [])),
        error: e => { this.error.set(httpErrorMessage(e, 'Impossible de charger les tentatives.')); }
      });
    }, error: e => { this.loading.set(false); this.error.set(httpErrorMessage(e, 'Impossible de charger le planning.')); } });
  }
}
