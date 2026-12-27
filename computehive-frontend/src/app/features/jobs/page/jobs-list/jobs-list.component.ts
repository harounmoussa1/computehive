import { downloadJobResult } from '../../service/result-download';
import { AppIcon } from '../../../../shared/components/app-icon/app-icon';
import { JobStatusComponent } from '../../../../shared/components/job-status/job-status';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { JobsUiModuleService } from '../../jobs-ui-module.service';
import { FilesApiService } from '../../../files/service/files-api.service';
import { StoredFile } from '../../../files/model/storedfile.model';
import { JobsApiService } from '../../service/jobs-api.service';
import { SubmitJobRequest } from '../../model/job.model';
import { readCustomParams } from './custom-config';

const DEFAULT_CONFIG = '{"epochs": 10, "learning_rate": 0.001, "batch_size": 64}';
@Component({ selector: 'app-jobs-list', standalone: true, imports: [DatePipe, DecimalPipe, RouterLink, ReactiveFormsModule, AppIcon, JobStatusComponent], templateUrl: './jobs-list.component.html', styleUrl: './jobs-list.component.scss' })
export class JobsListComponent implements OnInit {
 readonly vm = inject(JobsUiModuleService); private readonly fb = inject(FormBuilder); private readonly filesApi = inject(FilesApiService); private readonly jobsApi = inject(JobsApiService); readonly showForm = signal(false);
 readonly codeFiles = signal<StoredFile[]>([]); readonly datasetFiles = signal<StoredFile[]>([]);
 readonly form = this.fb.nonNullable.group({ name: ['', Validators.required], type: ['MNIST_TRAIN' as 'MNIST_TRAIN'|'CUSTOM'], epochs: [10, [Validators.required, Validators.min(1)]], learningRate: [0.001, [Validators.required, Validators.min(0.000001)]], batchSize: [64, [Validators.required, Validators.min(1)]], gpu: [false], minGpuMemoryMb: [0], codeFileId: [''], entrypoint: ['train.py'], config: [DEFAULT_CONFIG] });
 readonly selectedDatasets = signal<string[]>([]);
 readonly filesError = signal(false);
 private readonly codeId = signal('');
 private readonly selectedCode = computed(() => this.codeFiles().find(f => f.id === this.codeId()));
 readonly pythonFiles = computed(() => (this.selectedCode()?.entries ?? []).filter(e => e.endsWith('.py')));
 readonly missingRequirements = computed(() => !!this.selectedCode() && !this.selectedCode()!.entries.includes('requirements.txt'));
 toggleForm() { this.showForm.update(v => !v); }
 ngOnInit() { this.vm.load(); this.filesApi.getAll().subscribe({ next: files => { this.codeFiles.set(files.filter(f => f.kind === 'CODE')); this.datasetFiles.set(files.filter(f => f.kind === 'DATASET')); }, error: () => this.filesError.set(true) }); }
 downloadResult(jobId: string, fileName?: string | null) {
  this.jobsApi.downloadResult(jobId).subscribe({
   next: response => { try { downloadJobResult(response, fileName); } catch { this.vm.error.set('Nom original du résultat indisponible.'); } },
   error: () => this.vm.error.set('Le résultat est indisponible. Vérifiez que le job est terminé et qu’un artefact a été publié.')
  });
 }
 onCodeChange() {
  this.codeId.set(this.form.controls.codeFileId.value);
  const scripts = this.pythonFiles();
  this.form.controls.entrypoint.setValue(scripts.includes('train.py') ? 'train.py' : scripts[0] ?? '');
 }
 toggleDataset(id: string, checked: boolean) {
  this.selectedDatasets.update(ids => checked ? [...ids, id] : ids.filter(x => x !== id));
 }
 configError(): string | null {
  const result = readCustomParams(this.form.controls.config.value);
  return 'error' in result ? result.error : null;
 }
 submit() {
  const v = this.form.getRawValue();
  const requirements = { gpu: v.gpu, minGpuMemoryMb: v.gpu ? v.minGpuMemoryMb : 0 };
  let request: SubmitJobRequest;
  if (v.type === 'CUSTOM') {
   const custom = readCustomParams(v.config);
   if (this.form.controls.name.invalid) { this.vm.error.set('Donnez un nom au job.'); return; }
   if (!v.codeFileId || !v.entrypoint) { this.vm.error.set('Choisissez une archive de code et le script à lancer.'); return; }
   if ('error' in custom) { this.vm.error.set(custom.error); return; }
   request = { name: v.name, type: v.type, params: custom.params, requirements,
    code: { codeFileId: v.codeFileId, entrypoint: v.entrypoint, datasetFileIds: this.selectedDatasets(), config: v.config } };
  } else {
   if (this.form.invalid) { this.form.markAllAsTouched(); return; }
   request = { name: v.name, type: v.type, params: { epochs: v.epochs, learningRate: v.learningRate, batchSize: v.batchSize }, requirements };
  }
  this.vm.submit(request, () => this.resetForm());
 }
 private resetForm() {
  this.form.reset();
  this.codeId.set('');
  this.selectedDatasets.set([]);
  this.showForm.set(false);
 }
}
