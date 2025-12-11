import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';

export const authGuard: CanActivateFn = (route, state) => {
  const router = inject(Router);
  const token = localStorage.getItem('token');

  if (token) {
    try {
      const payload = JSON.parse(atob(token.split('.')[1]));
      const expiration = payload.exp * 1000; // segundos → milisegundos
      if (Date.now() < expiration) {
        return true; // Token válido
      } else {
        // ⏰ Token expirado
        localStorage.removeItem('token');
        router.navigate(['/']);
        return false;
      }
    } catch {
      localStorage.removeItem('token');
      router.navigate(['/']);
      return false;
    }
  }

  // No hay token, redirigir al login
  router.navigate(['/']);
  return false;
};
