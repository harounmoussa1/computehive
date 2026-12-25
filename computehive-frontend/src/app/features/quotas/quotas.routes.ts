import { Routes } from '@angular/router';
export const QUOTAS_ROUTES: Routes = [{ path: '', loadComponent: () => import('./page/quotas-list/quotas-list.component').then(m => m.QuotasListComponent) }];
