import { DiagnosticsApiService } from '../../../diagnostics/service/diagnostics-api.service';
import { Diagnosis } from '../../../diagnostics/model/diagnostic.model';
import { HttpErrorResponse } from '@angular/common/http';
import { finalize } from 'rxjs';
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
 private readonly diagnosticsApi=inject(DiagnosticsApiService);
 readonly diagnosis=signal<Diagnosis|null>(null);
 readonly diagnosisLoading=signal(false);
 readonly diagnosisError=signal<string|null>(null);
 readonly diagnosisMissing=signal(false);
 readonly diagnosisRetrying=signal(false);
 readonly canViewDiagnosis=()=>{ const u=this.auth.currentUser(); return !!u && (u.role==='ADMIN' || u.diagnosticsAllowed); };
 loadDiagnosis(id: string) {
  if (!this.canViewDiagnosis()) return;
  this.diagnosisLoading.set(true); this.diagnosisError.set(null); this.diagnosisMissing.set(false);
  this.diagnosticsApi.getForJob(id).pipe(finalize(()=>this.diagnosisLoading.set(false))).subscribe({
   next: d=>this.diagnosis.set(d),
   error: (e: HttpErrorResponse)=>{ this.diagnosis.set(null); if(e.status===404) this.diagnosisMissing.set(true);
    else this.diagnosisError.set(e.status===403?'Accès au diagnostic non autorisé.':httpErrorMessage(e,'Impossible de charger le diagnostic.')); }
  });
 }
 retryDiagnosis(id: string) {
  if (!this.canViewDiagnosis() || this.diagnosisRetrying()) return;
  this.diagnosisRetrying.set(true); this.diagnosisError.set(null);
  this.diagnosticsApi.retry(id).pipe(finalize(()=>this.diagnosisRetrying.set(false))).subscribe({
   next: d=>{this.diagnosis.set(d); this.diagnosisMissing.set(false);},
   error: e=>this.diagnosisError.set(httpErrorMessage(e,'Relance du diagnostic impossible.'))
  });
 }
 readonly data=signal<JobDetails|null>(null); readonly error=signal<string|null>(null);
 downloadResult(id: string, fileName?: string | null) {
  this.jobsApi.downloadResult(id).subscribe({
   next: response => { try { downloadJobResult(response, fileName); } catch { this.error.set('Nom original du résultat indisponible.'); } },
   error: () => this.error.set('Le résultat est indisponible. Vérifiez que le job est terminé et qu’un artefact a été publié.')
  });
 }
 ngOnInit(){ const id=this.route.snapshot.paramMap.get('id'); if(!id)return; const req=this.auth.isAdmin()?this.api.adminJob(id):this.api.memberJob(id); req.subscribe({next:v=>{this.data.set(v); if(this.canViewDiagnosis()) this.loadDiagnosis(id);},error:e=>this.error.set(httpErrorMessage(e,'Impossible de charger ce job.'))}); }
}
