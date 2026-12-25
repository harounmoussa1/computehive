import { Routes } from '@angular/router';
export const DIAGNOSTICS_ROUTES: Routes = [{ path: '', loadComponent: () => import('./page/diagnostics-list/diagnostics-list.component').then(m => m.DiagnosticsListComponent) }];
