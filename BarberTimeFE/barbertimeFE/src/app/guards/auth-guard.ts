import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth-service';

export const authGuard = (rolesPermitidos: string[]): CanActivateFn => {
  return (route, state) => {
    const authService = inject(AuthService);
    const router = inject(Router);
    
    const user = authService.usuarioActual();

    if (!user) {
      // Si no está logueado, lo manda al login
      router.navigate(['/iniciar-sesion']);
      return false;
    }

    if (rolesPermitidos.includes(user.tipo)) {
      // Si su rol está permitido, lo deja pasar
      return true;
    }

    // Si intenta entrar a una vista que no es suya, lo devolvemos a su panel
    switch (user.tipo) {
      case 'Super': router.navigate(['/gui-super']); break;
      case 'Administrador': router.navigate(['/gui-administrador']); break;
      case 'Peluquero': router.navigate(['/gui-peluquero']); break;
      case 'Cliente': router.navigate(['/gui-cliente']); break;
      default: router.navigate(['/iniciar-sesion']); break;
    }
    return false;
  };
};