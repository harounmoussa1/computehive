import { AppIcon } from '../../../../shared/components/app-icon/app-icon';
import { JobStatusComponent } from '../../../../shared/components/job-status/job-status';
import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { JobsUiModuleService } from '../../jobs-ui-module.service';
import { FilesApiService } from '../../../files/service/files-api.service';
import { StoredFile } from '../../../files/model/storedfile.model';
import { JobsApiService } from '../../service/jobs-api.service';
@Component({ selector: 'app-jobs-list', standalone: true, imports: [DatePipe, DecimalPipe, RouterLink, ReactiveFormsModule, AppIcon, JobStatusComponent], templateUrl: './jobs-list.component.html', styleUrl: './jobs-list.component.scss' })
export class JobsListComponent implements OnInit {
 readonly vm = inject(JobsUiModuleService); private readonly fb = inject(FormBuilder); private readonly filesApi = inject(FilesApiService); private readonly jobsApi = inject(JobsApiService); readonly showForm = signal(false);
 readonly codeFiles = signal<StoredFile[]>([]); readonly datasetFiles = signal<StoredFile[]>([]);
 readonly form = this.fb.nonNullable.group({ name: ['', Validators.required], type: ['MNIST_TRAIN' as 'MNIST_TRAIN'|'CUSTOM'], epochs: [10, [Validators.required, Validators.min(1)]], learningRate: [0.001, [Validators.required, Validators.min(0.000001)]], batchSize: [64, [Validators.required, Validators.min(1)]], gpu: [false], minGpuMemoryMb: [0], codeFileId: [''], entrypoint: ['train.py'], datasetFileIds: [''], config: [''] });
 toggleForm() { this.showForm.update(v => !v); }
 ngOnInit() { this.vm.load(); this.filesApi.getAll().subscribe({ next: files => { this.codeFiles.set(files.filter(f => f.kind === 'CODE')); this.datasetFiles.set(files.filter(f => f.kind === 'DATASET')); } }); }
 downloadResult(jobId: string, jobName: string) {
  this.jobsApi.downloadResult(jobId).subscribe({
   next: blob => { const url = URL.createObjectURL(blob); const link = document.createElement('a'); link.href = url; link.download = `result-${jobName || jobId}.bin`; link.click(); URL.revokeObjectURL(url); },
   error: () => this.vm.error.set('Le résultat est indisponible. Vérifiez que le job est terminé et qu’un artefact a été publié.')
  });
 }
 submit() { if (this.form.invalid) { this.form.markAllAsTouched(); return; } const v = this.form.getRawValue(); if (v.type === 'CUSTOM' && (!v.codeFileId || !v.entrypoint.trim())) { this.vm.error.set('Pour un job CUSTOM, choisissez une archive de code et un entrypoint.'); return; } const request = { name: v.name, type: v.type, params: { epochs: v.epochs, learningRate: v.learningRate, batchSize: v.batchSize }, requirements: { gpu: v.gpu, minGpuMemoryMb: v.gpu ? v.minGpuMemoryMb : 0 }, ...(v.type === 'CUSTOM' ? { code: { codeFileId: v.codeFileId, entrypoint: v.entrypoint.trim(), datasetFileIds: v.datasetFileIds.split(',').map(x => x.trim()).filter(Boolean), config: v.config } } : {}) }; this.vm.submit(request, () => { this.form.reset({ name: '', type: 'MNIST_TRAIN', epochs: 10, learningRate: 0.001, batchSize: 64, gpu: false, minGpuMemoryMb: 0, codeFileId: '', entrypoint: 'train.py', datasetFileIds: '', config: '' }); this.showForm.set(false); }); }
}
