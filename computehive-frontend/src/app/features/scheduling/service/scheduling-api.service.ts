import { Injectable, inject } from '@angular/core';
import { DashboardApiService } from '../../dashboard/service/dashboard-api.service';
import { AuthUiModuleService } from '../../auth/auth-ui-module.service';
@Injectable({ providedIn: 'root' })
export class SchedulingApiService {
  private readonly dashboard = inject(DashboardApiService); private readonly auth = inject(AuthUiModuleService);
  jobDetails(id: string) { return this.auth.isAdmin() ? this.dashboard.adminJob(id) : this.dashboard.memberJob(id); }
}
