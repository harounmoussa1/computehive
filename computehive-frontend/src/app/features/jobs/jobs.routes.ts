import { Routes } from '@angular/router';
export const JOBS_ROUTES: Routes = [
 { path: '', loadComponent: () => import('./page/jobs-list/jobs-list.component').then(m => m.JobsListComponent) },
 { path: ':id', loadComponent: () => import('./page/job-details/job-details.component').then(m => m.JobDetailsComponent) }
];
