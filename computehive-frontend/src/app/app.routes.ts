import { Routes } from '@angular/router';
import { authGuard } from './core/auth/auth.guard';
import { adminGuard } from './core/auth/admin.guard';
import { diagnosticsGuard } from './core/auth/diagnostics.guard';
export const routes: Routes = [
 { path: 'auth', loadComponent: () => import('./layouts/auth-layout/auth-layout').then(m => m.AuthLayoutComponent), children: [{ path: '', loadChildren: () => import('./features/auth/auth.routes').then(m => m.AUTH_ROUTES) }] },
 { path: '', pathMatch: 'full', redirectTo: 'auth/login' },
 { path: '', canActivate: [authGuard], loadComponent: () => import('./layouts/dashboard-layout/dashboard-layout').then(m => m.DashboardLayoutComponent), children: [
  { path: 'dashboard', loadChildren: () => import('./features/dashboard/dashboard.routes').then(m => m.DASHBOARD_ROUTES) },
  { path: 'users', canActivate: [adminGuard], loadChildren: () => import('./features/users/users.routes').then(m => m.USERS_ROUTES) },
  { path: 'jobs', loadChildren: () => import('./features/jobs/jobs.routes').then(m => m.JOBS_ROUTES) },
  { path: 'machines', canActivate: [adminGuard], loadChildren: () => import('./features/machines/machines.routes').then(m => m.MACHINES_ROUTES) },
  { path: 'files', loadChildren: () => import('./features/files/files.routes').then(m => m.FILES_ROUTES) },
  { path: 'quotas', loadChildren: () => import('./features/quotas/quotas.routes').then(m => m.QUOTAS_ROUTES) },
  { path: 'diagnostics', canActivate: [diagnosticsGuard], loadChildren: () => import('./features/diagnostics/diagnostics.routes').then(m => m.DIAGNOSTICS_ROUTES) },
  { path: 'scheduling', loadChildren: () => import('./features/scheduling/scheduling.routes').then(m => m.SCHEDULING_ROUTES) },
  { path: '', pathMatch: 'full', redirectTo: 'dashboard' }
 ]},
 { path: '**', redirectTo: 'auth/login' }
];
