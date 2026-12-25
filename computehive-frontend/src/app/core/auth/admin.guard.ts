import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { map } from 'rxjs';
import { AuthUiModuleService } from '../../features/auth/auth-ui-module.service';
export const adminGuard: CanActivateFn = () => {
  const auth = inject(AuthUiModuleService); const router = inject(Router);
  return auth.restoreSession().pipe(map(user => user?.role === 'ADMIN' ? true : router.createUrlTree(['/dashboard'])));
};
