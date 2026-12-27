import { Component, OnInit, computed, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { DashboardUiModuleService } from '../../dashboard-ui-module.service';
import { AuthUiModuleService } from '../../../auth/auth-ui-module.service';
import { API_BASE_URL } from '../../../../core/http/api.config';

@Component({ selector: 'app-dashboard-home', standalone: true, imports: [RouterLink], templateUrl: './dashboard-home.html', styleUrl: './dashboard-home.scss' })
export class DashboardHome implements OnInit {
  readonly dashboard = inject(DashboardUiModuleService);
  readonly auth = inject(AuthUiModuleService);
  readonly done = computed(() => this.dashboard.snapshot()?.jobs.filter(j => j.status === 'DONE') ?? []);

  ngOnInit(): void { this.dashboard.load(); }

  resultUrl(id: string): string { return `${API_BASE_URL}/jobs/${encodeURIComponent(id)}/result`; }

  /** Exporte en CSV les tâches présentes dans l'instantané du tableau de bord. */
  downloadReport(): void {
    const jobs = this.dashboard.snapshot()?.jobs ?? [];
    // Les guillemets et les débuts de formule sont neutralisés pour les tableurs.
    const cell = (v: unknown) => `"${String(v ?? '').replace(/^[=+\-@\t\r]/, "'$&").replace(/"/g, '""')}"`;
    const rows = [['Identifiant', 'Nom', 'Statut', 'Précision', 'Dernière perte', 'Soumise le', 'Terminée le'],
      ...jobs.map(j => [j.id, j.name, j.status, j.accuracy, j.lastLoss, j.submittedAt, j.finishedAt])];
    const csv = '\uFEFF' + rows.map(r => r.map(cell).join(';')).join('\r\n');
    const url = URL.createObjectURL(new Blob([csv], { type: 'text/csv;charset=utf-8' }));
    const a = document.createElement('a');
    a.href = url;
    a.download = `computehive-rapport-${new Date().toISOString().slice(0, 10)}.csv`;
    a.click();
    URL.revokeObjectURL(url);
  }
}
