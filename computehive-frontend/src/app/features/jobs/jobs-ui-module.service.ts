import { Injectable, inject, signal } from '@angular/core';
import { finalize } from 'rxjs';
import { JobsApiService } from './service/jobs-api.service';
import { Job, SubmitJobRequest } from './model/job.model';
import { httpErrorMessage } from '../../shared/utils/http-error';
@Injectable({ providedIn: 'root' })
export class JobsUiModuleService {
  private readonly api = inject(JobsApiService); readonly items = signal<Job[]>([]);
  readonly loading = signal(false); readonly saving = signal(false); readonly error = signal<string | null>(null);
  load(): void { this.loading.set(true); this.error.set(null); this.api.getAll().pipe(finalize(() => this.loading.set(false))).subscribe({ next: v => this.items.set(v), error: e => this.error.set(httpErrorMessage(e, 'Impossible de charger les jobs.')) }); }
  submit(request: SubmitJobRequest, done: () => void): void { this.saving.set(true); this.error.set(null); this.api.submit(request).pipe(finalize(() => this.saving.set(false))).subscribe({ next: () => { this.load(); done(); }, error: e => this.error.set(httpErrorMessage(e, 'Soumission du job impossible.')) }); }
  cancel(job: Job): void { this.error.set(null); this.api.cancel(job.id).subscribe({ next: () => this.load(), error: e => this.error.set(httpErrorMessage(e, 'Annulation impossible.')) }); }
}
