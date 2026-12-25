import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe, PercentPipe } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { DashboardApiService } from '../../../dashboard/service/dashboard-api.service';
import { AuthUiModuleService } from '../../../auth/auth-ui-module.service';
import { JobDetails } from '../../../dashboard/model/dashboard.model';
import { httpErrorMessage } from '../../../../shared/utils/http-error';
@Component({ selector: 'app-job-details', standalone: true, imports: [DatePipe, PercentPipe, RouterLink], templateUrl: './job-details.component.html' })
export class JobDetailsComponent implements OnInit {
 private readonly route=inject(ActivatedRoute); private readonly api=inject(DashboardApiService); private readonly auth=inject(AuthUiModuleService);
 readonly data=signal<JobDetails|null>(null); readonly error=signal<string|null>(null);
 ngOnInit(){ const id=this.route.snapshot.paramMap.get('id'); if(!id)return; const req=this.auth.isAdmin()?this.api.adminJob(id):this.api.memberJob(id); req.subscribe({next:v=>this.data.set(v),error:e=>this.error.set(httpErrorMessage(e,'Impossible de charger ce job.'))}); }
}
