import { downloadJobResult } from '../../service/result-download';
import { AppIcon } from '../../../../shared/components/app-icon/app-icon';
import { JobStatusComponent } from '../../../../shared/components/job-status/job-status';
import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { DashboardApiService } from '../../../dashboard/service/dashboard-api.service';
import { JobsApiService } from '../../service/jobs-api.service';
import { AuthUiModuleService } from '../../../auth/auth-ui-module.service';
import { JobDetails } from '../../../dashboard/model/dashboard.model';
import { httpErrorMessage } from '../../../../shared/utils/http-error';
@Component({ selector: 'app-job-details', standalone: true, imports: [DatePipe, DecimalPipe, RouterLink, AppIcon, JobStatusComponent], templateUrl: './job-details.component.html' })
export class JobDetailsComponent implements OnInit {
 private readonly route=inject(ActivatedRoute); private readonly api=inject(DashboardApiService); private readonly jobsApi=inject(JobsApiService); private readonly auth=inject(AuthUiModuleService);
 readonly data=signal<JobDetails|null>(null); readonly error=signal<string|null>(null);
 downloadResult(id: string, fileName?: string | null) {
  this.jobsApi.downloadResult(id).subscribe({
   next: response => { try { downloadJobResult(response, fileName); } catch { this.error.set('Nom original du résultat indisponible.'); } },
   error: () => this.error.set('Le résultat est indisponible. Vérifiez que le job est terminé et qu’un artefact a été publié.')
  });
 }
 ngOnInit(){ const id=this.route.snapshot.paramMap.get('id'); if(!id)return; const req=this.auth.isAdmin()?this.api.adminJob(id):this.api.memberJob(id); req.subscribe({next:v=>this.data.set(v),error:e=>this.error.set(httpErrorMessage(e,'Impossible de charger ce job.'))}); }
}
