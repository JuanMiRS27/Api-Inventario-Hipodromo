import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { MatSnackBar } from '@angular/material/snack-bar';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { AuthService } from './auth.service';

export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthService);
  const router = inject(Router);
  const snack = inject(MatSnackBar);

  return next(req).pipe(
    catchError((err: HttpErrorResponse) => {
      if (err.status === 401 && !req.url.includes('/auth/login')) {
        auth.clearSession();
        void router.navigate(['/auth']);
        return throwError(() => err);
      }
      if (err.status === 404 && req.url.includes('/photo')) {
        return throwError(() => err);
      }
      const msg =
        typeof err.error === 'object' && err.error && 'message' in err.error
          ? String((err.error as { message: string }).message)
          : err.message || 'Error del servidor';
      snack.open(msg, 'Cerrar', { duration: 4800, horizontalPosition: 'end', verticalPosition: 'bottom' });
      return throwError(() => err);
    }),
  );
};
