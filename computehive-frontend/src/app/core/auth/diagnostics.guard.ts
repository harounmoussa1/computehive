import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { map } from 'rxjs';
import { AuthUiModuleService } from '../../features/auth/auth-ui-module.service';
export const diagnosticsGuard: CanActivateFn = () => {
  const auth = inject(AuthUiModuleService); const router = inject(Router);
  return auth.restoreSession().pipe(map(user => user && (user.role === 'ADMIN' || user.diagnosticsAllowed) ? true : router.createUrlTree(['/dashboard'])));
};
