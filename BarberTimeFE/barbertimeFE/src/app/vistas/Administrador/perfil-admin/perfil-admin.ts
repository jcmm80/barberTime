import { Component, OnInit, inject, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms'; // <-- IMPORTANTE AÑADIR
import { PeluqueriaService } from '../../../services/peluqueria-services';
import { PeluqueriaResponse } from '../../../modelo/peluqueria';
import { AuthService } from '../../../services/auth-service';
import { AdministradorService } from '../../../services/administrador-service';

@Component({
  selector: 'app-perfil-admin',
  standalone: true,
  imports: [CommonModule, FormsModule], // <-- AÑADIR FormsModule
  templateUrl: './perfil-admin.html',
  styleUrls: ['./perfil-admin.scss']
})
export class PerfilAdmin implements OnInit {
  private peluqueriaService = inject(PeluqueriaService);
  private authService = inject(AuthService);
  private adminService = inject(AdministradorService);
  private cdr = inject(ChangeDetectorRef);

  datosAdmin: any = null;
  peluqueria: PeluqueriaResponse | null = null;
  cargando: boolean = true;

  // Variables para la edición
  modoEdicion: boolean = false;
  adminEditado: any = {};
  mensajeExito: string = '';
  mensajeError: string = '';

  ngOnInit() {
    this.cargarDatos();
  }

  cargarDatos() {
    const sessionUser = this.authService.obtenerUsuarioLocal();
    
    if (sessionUser && sessionUser.id) {
      this.adminService.obtenerPorId(sessionUser.id).subscribe({
        next: (adminCompleto) => {
          this.datosAdmin = { ...sessionUser, ...adminCompleto };
          
          if (this.datosAdmin.peluqueriaId) {
            this.cargarPeluqueria(this.datosAdmin.peluqueriaId);
          } else {
            this.cargando = false;
          }
          this.cdr.detectChanges();
        },
        error: (err) => {
          this.datosAdmin = sessionUser; 
          this.cargando = false;
        }
      });
    } else {
      this.cargando = false;
    }
  }

  private cargarPeluqueria(id: number) {
    this.peluqueriaService.obtenerPorId(id).subscribe({
      next: (data) => {
        this.peluqueria = data;
        this.cargando = false;
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.cargando = false;
      }
    });
  }

  // --- LÓGICA DE EDICIÓN ---
  activarEdicion() {
    // Copiamos los datos actuales al objeto de edición
    this.adminEditado = { ...this.datosAdmin, password: '' }; 
    this.modoEdicion = true;
    this.mensajeExito = '';
    this.mensajeError = '';
  }

  cancelarEdicion() {
    this.modoEdicion = false;
  }

  guardarCambios() {
    this.mensajeError = '';
    
    // Validación básica
    if (!this.adminEditado.nombre || !this.adminEditado.apellido || !this.adminEditado.login) {
      this.mensajeError = "Nombre, apellido y usuario son obligatorios.";
      return;
    }

    this.adminService.actualizar(this.adminEditado.id, this.adminEditado).subscribe({
      next: (res) => {
        this.mensajeExito = "Perfil actualizado correctamente.";
        this.modoEdicion = false;
        
        // Recargamos los datos para ver los cambios reflejados
        this.cargarDatos(); 
        
        // Ocultar mensaje de éxito después de 3 segundos
        setTimeout(() => this.mensajeExito = '', 3000);
      },
      error: (err) => {
        this.mensajeError = "Error al actualizar: " + (err.error?.message || 'Revisa los datos');
      }
    });
  }
}