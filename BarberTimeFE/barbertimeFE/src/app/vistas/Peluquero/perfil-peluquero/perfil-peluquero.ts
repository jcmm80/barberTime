import { Component, OnInit, inject, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms'; // <-- Importante para ngModel
import { PeluqueroService } from '../../../services/peluquero-services';
import { PeluqueriaService } from '../../../services/peluqueria-services';
import { AuthService } from '../../../services/auth-service';
import { PeluqueroRequest } from '../../../modelo/peluquero';

@Component({
  selector: 'app-perfil-peluquero',
  standalone: true,
  imports: [CommonModule, FormsModule], // <-- Agregar FormsModule
  templateUrl: './perfil-peluquero.html',
  styleUrls: ['./perfil-peluquero.scss']
})
export class PerfilPeluquero implements OnInit {
  private peluqueroService = inject(PeluqueroService);
  private peluqueriaService = inject(PeluqueriaService);
  private authService = inject(AuthService);
  private cdr = inject(ChangeDetectorRef);

  peluqueroData: any = null;
  nombrePeluqueria: string = 'Cargando...';
  
  modoEdicion: boolean = false;
  datosEditados: any = {}; // Guardará los datos mientras se editan

  ngOnInit() {
    this.cargarPerfil();
  }

  cargarPerfil() {
    const session = this.authService.obtenerUsuarioLocal();
    if (session && session.id) {
      this.peluqueroService.obtenerPorId(session.id).subscribe({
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
          console.error('Error cargando perfil', err);
          this.peluqueroData = session;
        }
      });
    }
  }

  activarEdicion() {
    // Copiamos los datos actuales para no modificar la vista hasta guardar
    this.datosEditados = { ...this.peluqueroData };
    // Mantenemos las credenciales que no se editan aquí
    this.datosEditados.password = ''; // No mostramos la contraseña actual
    this.modoEdicion = true;
  }

  cancelarEdicion() {
    this.modoEdicion = false;
    this.datosEditados = {};
  }

  guardarCambios() {
    // Preparamos el request completo (el backend usualmente espera todos los campos)
    const request: PeluqueroRequest = {
      login: this.peluqueroData.login,
      password: this.datosEditados.password, // Si está vacío, el backend debe ignorarlo o mantener la anterior
      email: this.datosEditados.email,
      nombre: this.datosEditados.nombre,
      apellido: this.datosEditados.apellido,
      identificacion: this.datosEditados.identificacion,
      telefono: this.datosEditados.telefono,
      especialidad: this.datosEditados.especialidad,
      fechaIngreso: this.datosEditados.fechaIngreso || new Date().toISOString().split('T')[0],
      peluqueriaId: this.peluqueroData.peluqueriaId
    };

    this.peluqueroService.actualizar(this.peluqueroData.id, request).subscribe({
      next: (data) => {
        alert('Perfil actualizado correctamente');
        this.peluqueroData = data; // Actualizamos la vista con los nuevos datos
        this.modoEdicion = false;
        this.cdr.detectChanges();
      },
      error: (err) => alert('Error al actualizar: ' + err.message)
    });
  }
}