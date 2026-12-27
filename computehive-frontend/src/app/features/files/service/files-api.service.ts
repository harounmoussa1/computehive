import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpEvent } from '@angular/common/http';
import { API_BASE_URL, API_ENDPOINTS } from '../../../core/http/api.config';
import { FileKind, StoredFile } from '../model/storedfile.model';
@Injectable({ providedIn: 'root' })
export class FilesApiService {
 private readonly http = inject(HttpClient);
 private readonly url = `${API_BASE_URL}${API_ENDPOINTS.library}`;
 getAll(kind?: FileKind) { return this.http.get<StoredFile[]>(this.url, { params: kind ? { kind } : {}, withCredentials: true }); }
 upload(file: File, kind: FileKind) {
  return this.http.post<StoredFile>(`${this.url}/${kind === 'CODE' ? 'code' : 'datasets'}/${encodeURIComponent(file.name)}`, file, {
   headers: { 'Content-Type': 'application/zip' }, withCredentials: true, observe: 'events', reportProgress: true
  });
 }
 delete(id: string) { return this.http.delete<void>(`${this.url}/${encodeURIComponent(id)}`, { withCredentials: true }); }
 downloadUrl(sha256: string) { return `${API_BASE_URL}/files/${encodeURIComponent(sha256)}`; }
}
