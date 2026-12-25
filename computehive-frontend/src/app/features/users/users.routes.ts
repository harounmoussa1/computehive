import { Routes } from '@angular/router';
export const USERS_ROUTES: Routes = [{ path: '', loadComponent: () => import('./page/users-list/users-list.component').then(m => m.UsersListComponent) }];
