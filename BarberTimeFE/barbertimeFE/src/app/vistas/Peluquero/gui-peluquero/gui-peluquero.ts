import { Component, inject, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, Router } from '@angular/router';
import { AuthService } from '../../../services/auth-service';
import { PeluqueroService } from '../../../services/peluquero-services';
import { PeluqueriaService } from '../../../services/peluqueria-services';

@Component({
  selector: 'app-gui-peluquero',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './gui-peluquero.html',
  styleUrls: ['./gui-peluquero.scss']
})
export class GuiPeluquero implements OnInit {
  private authService = inject(AuthService);
  private peluqueroService = inject(PeluqueroService);
  private peluqueriaService = inject(PeluqueriaService);
  private router = inject(Router);
  private cdr = inject(ChangeDetectorRef);

  peluqueroData: any = null;
  nombrePeluqueria: string = 'Cargando sede...';
  menuAbierto: boolean = false;

  ngOnInit() {
    const sessionUser = this.authService.obtenerUsuarioLocal();
    
    if (sessionUser && sessionUser.id) {
      this.peluqueroService.obtenerPorId(sessionUser.id).subscribe({
        next: (data) => {
          this.peluqueroData = data;
          
          if (this.peluqueroData.peluqueriaId) {
            this.peluqueriaService.obtenerPorId(this.peluqueroData.peluqueriaId).subscribe({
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
          console.error('Error trayendo datos del peluquero', err);
          this.peluqueroData = sessionUser;
        }
      });
    }
  }

  toggleMenu() {
    this.menuAbierto = !this.menuAbierto;
  }

  cerrarSesion() {
    this.authService.logout(); 
    this.router.navigate(['/iniciar-sesion']);
  }
}