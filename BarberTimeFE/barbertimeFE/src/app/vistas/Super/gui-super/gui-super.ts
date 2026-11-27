import { Component, inject } from '@angular/core';
import { RouterModule, Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { AuthService } from '../../../services/auth-service';

@Component({
  standalone: true,
  imports: [CommonModule, RouterModule],
  selector: 'app-gui-super',
  styleUrl: './gui-super.scss',
  templateUrl: './gui-super.html',
})
export class GuiSuper {

  private authService = inject(AuthService);
  private router = inject(Router);

  // Obtenemos el nombre del usuario logueado desde el Signal
  usuario = this.authService.usuarioActual();

  cerrarSesion() {
    this.authService.logout();
    this.router.navigate(['/iniciar-sesion']);
  }
}

