import { Component, inject, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, Router } from '@angular/router';
import { AuthService } from '../../../services/auth-service';
import { AdministradorService } from '../../../services/administrador-service'; // Nuevo
import { PeluqueriaService } from '../../../services/peluqueria-services';

@Component({
  selector: 'app-gui-administrador',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './gui-administrador.html',
  styleUrls: ['./gui-administrador.scss']
})
export class GuiAdministrador implements OnInit {
  private authService = inject(AuthService);
  private adminService = inject(AdministradorService); // Inyectado
  private peluqueriaService = inject(PeluqueriaService);
  private router = inject(Router);
  private cdr = inject(ChangeDetectorRef);

  // Variable que guardará toda la información
  adminData: any = null;
  nombrePeluqueria: string = 'Cargando sede...';

  ngOnInit() {
    const sessionUser = this.authService.obtenerUsuarioLocal();
    
    if (sessionUser && sessionUser.id) {
      // Consultamos el endpoint del backend para traer todo
      this.adminService.obtenerPorId(sessionUser.id).subscribe({
        next: (data) => {
          this.adminData = data; // Aquí ya tenemos nombre, apellido, código, etc.
          
          // Ahora buscamos el nombre de la peluquería
          if (this.adminData.peluqueriaId) {
            this.peluqueriaService.obtenerPorId(this.adminData.peluqueriaId).subscribe({
              next: (peluqueria) => {
                this.nombrePeluqueria = peluqueria.nombre;
                this.cdr.detectChanges();
              },
              error: () => this.nombrePeluqueria = 'Sede no encontrada'
            });
          }
          this.cdr.detectChanges();
        },
        error: (err) => {
          console.error('Error trayendo datos del admin', err);
          // Fallback: usamos los datos básicos del localStorage
          this.adminData = sessionUser;
        }
      });
    }
  }

  cerrarSesion() {
    this.authService.logout(); 
    this.router.navigate(['/iniciar-sesion']);
  }
}