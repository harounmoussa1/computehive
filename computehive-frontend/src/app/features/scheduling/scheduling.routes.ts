import { Routes } from '@angular/router';
export const SCHEDULING_ROUTES: Routes = [{ path: '', loadComponent: () => import('./page/scheduling-list/scheduling-list.component').then(m => m.SchedulingListComponent) }];
