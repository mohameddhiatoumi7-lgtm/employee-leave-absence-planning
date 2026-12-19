import { HttpInterceptorFn } from '@angular/common/http';
import { CanActivateFn, Router } from '@angular/router';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { AuthService } from './auth.service';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthService);
  const t = auth.token();
  const r = t ? req.clone({ setHeaders: { Authorization: `Bearer ${t}` } }) : req;
  return next(r).pipe(catchError(e => {
    if (e.status === 401 && !req.url.includes('/auth/login')) auth.logout();
    return throwError(() => e);
  }));
};

export const authGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  return auth.user() ? true : inject(Router).parseUrl('/login');
};

export const gererGuard: CanActivateFn = () => inject(AuthService).peutGerer() ? true : inject(Router).parseUrl('/');
export const managerGuard: CanActivateFn = () => inject(AuthService).estManager() ? true : inject(Router).parseUrl('/');
export const rhGuard: CanActivateFn = () => inject(AuthService).estRh() ? true : inject(Router).parseUrl('/');
