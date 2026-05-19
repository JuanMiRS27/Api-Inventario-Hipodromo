import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from './auth.service';

export const staffGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  const router = inject(Router);
  const role = auth.user()?.role;
  if (role === 'ADMIN' || role === 'OPERADOR') {
    return true;
  }
  return router.createUrlTree(['/app', 'inicio']);
};
