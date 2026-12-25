import { Injectable, inject, signal } from '@angular/core';
import { finalize } from 'rxjs';
import { DiagnosticsApiService } from './service/diagnostics-api.service';
import { Diagnosis } from './model/diagnostic.model';
import { httpErrorMessage } from '../../shared/utils/http-error';
@Injectable({ providedIn: 'root' })
export class DiagnosticsUiModuleService {
  private readonly api = inject(DiagnosticsApiService); readonly item = signal<Diagnosis | null>(null);
  readonly loading = signal(false); readonly retrying = signal(false); readonly error = signal<string | null>(null);
  load(jobId: string): void { this.loading.set(true); this.error.set(null); this.api.getForJob(jobId).pipe(finalize(() => this.loading.set(false))).subscribe({ next: v => this.item.set(v), error: e => { this.item.set(null); this.error.set(httpErrorMessage(e, 'Aucun diagnostic disponible pour ce job.')); } }); }
  retry(jobId: string): void { this.retrying.set(true); this.error.set(null); this.api.retry(jobId).pipe(finalize(() => this.retrying.set(false))).subscribe({ next: v => this.item.set(v), error: e => this.error.set(httpErrorMessage(e, 'Relance du diagnostic impossible.')) }); }
}
