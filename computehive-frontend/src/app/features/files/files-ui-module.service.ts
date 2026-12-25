import { Injectable, inject, signal } from '@angular/core';
import { finalize } from 'rxjs';
import { FilesApiService } from './service/files-api.service';
import { FileKind, StoredFile } from './model/storedfile.model';
import { httpErrorMessage } from '../../shared/utils/http-error';
@Injectable({ providedIn: 'root' })
export class FilesUiModuleService {
  private readonly api = inject(FilesApiService); readonly items = signal<StoredFile[]>([]);
  readonly loading = signal(false); readonly saving = signal(false); readonly error = signal<string | null>(null);
  load(): void { this.loading.set(true); this.error.set(null); this.api.getAll().pipe(finalize(() => this.loading.set(false))).subscribe({ next: v => this.items.set(v), error: e => this.error.set(httpErrorMessage(e, 'Impossible de charger la bibliothèque.')) }); }
  upload(file: File, kind: FileKind): void { this.saving.set(true); this.error.set(null); this.api.upload(file, kind).pipe(finalize(() => this.saving.set(false))).subscribe({ next: () => this.load(), error: e => this.error.set(httpErrorMessage(e, 'Envoi du fichier impossible. Vérifiez que le fichier est un ZIP.')) }); }
  delete(file: StoredFile): void { this.api.delete(file.id).subscribe({ next: () => this.load(), error: e => this.error.set(httpErrorMessage(e, 'Suppression impossible.')) }); }
}
