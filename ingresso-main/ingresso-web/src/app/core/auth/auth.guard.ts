import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from './auth.service';

export const authGuard: CanActivateFn = () =>
  inject(AuthService).isAuthenticated() || inject(Router).createUrlTree(['/entrar']);

export const guestGuard: CanActivateFn = () =>
  !inject(AuthService).isAuthenticated() || inject(Router).createUrlTree(['/conta']);

export const roleGuard: CanActivateFn = (route) => {
  const auth = inject(AuthService);
  const router = inject(Router);
  if (!auth.isAuthenticated()) return router.createUrlTree(['/entrar']);
  const roles = route.data['perfis'];
  if (!Array.isArray(roles) || roles.some((role: unknown) =>
    typeof role === 'string' && (auth.session()?.perfis.includes(role) ?? false),
  )) return true;
  return router.createUrlTree(['/receitas']);
};
