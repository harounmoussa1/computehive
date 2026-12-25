import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { API_BASE_URL, API_ENDPOINTS } from '../../../core/http/api.config';
import { Machine } from '../model/machine.model';
@Injectable({ providedIn: 'root' })
export class MachinesApiService {
  private readonly http = inject(HttpClient); private readonly url = `${API_BASE_URL}${API_ENDPOINTS.machines}`;
  getAll() { return this.http.get<Machine[]>(this.url, { withCredentials: true }); }
  getAvailable() { return this.http.get<Machine[]>(`${this.url}/available`, { withCredentials: true }); }
  getById(id: string) { return this.http.get<Machine>(`${this.url}/${encodeURIComponent(id)}`, { withCredentials: true }); }
}
