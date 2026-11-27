import { Component, OnInit, inject, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AdministradorService } from '../../../services/administrador-service';
import { PeluqueriaService } from '../../../services/peluqueria-services';
import { AdministradorRequest, AdministradorResponse } from '../../../modelo/administrador';
import { PeluqueriaResponse } from '../../../modelo/peluqueria';

@Component({
  selector: 'app-gestor-administradores',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './gestor-administradores.html',
  styleUrls: ['./gestor-administradores.scss']
})
export class GestorAdministradores implements OnInit {
  private administradorService = inject(AdministradorService);
  private peluqueriaService = inject(PeluqueriaService);
  private cdr = inject(ChangeDetectorRef);

  nuevoAdministrador: AdministradorRequest = this.limpiarFormulario();
  
  peluquerias: PeluqueriaResponse[] = [];
  peluqueriasFiltradas: PeluqueriaResponse[] = [];
  terminoBusqueda: string = '';
  peluqueriaSeleccionada: PeluqueriaResponse | null = null;

  // Esta lista ahora solo tendrá los administradores de la peluquería seleccionada
  administradores: AdministradorResponse[] = [];

  mensajeExito: string = '';
  mensajeError: string = '';

  ngOnInit(): void {
    this.cargarPeluquerias();
  }

  cargarPeluquerias() {
    this.peluqueriaService.obtenerTodas().subscribe({
      next: (data) => {
        this.peluquerias = data;
        this.peluqueriasFiltradas = data;
        this.cdr.detectChanges();
      },
      error: (err) => console.error('Error cargando peluquerías', err)
    });
  }

  filtrarPeluquerias() {
    if (!this.terminoBusqueda.trim()) {
      this.peluqueriasFiltradas = this.peluquerias;
    } else {
      const termino = this.terminoBusqueda.toLowerCase();
      this.peluqueriasFiltradas = this.peluquerias.filter(p => 
        p.nombre.toLowerCase().includes(termino) || 
        p.ciudad.toLowerCase().includes(termino)
      );
    }
  }

  // MODIFICADO: Al seleccionar, cargamos sus administradores
  seleccionarPeluqueria(peluqueria: PeluqueriaResponse) {
    this.peluqueriaSeleccionada = peluqueria;
    this.nuevoAdministrador.peluqueriaId = peluqueria.id;
    
    // Llamamos al endpoint que tienes en la captura
    this.cargarAdministradoresPorPeluqueria(peluqueria.id);
    this.cdr.detectChanges();
  }

  // NUEVO MÉTODO: Consume el endpoint de la captura
  cargarAdministradoresPorPeluqueria(peluqueriaId: number) {
    this.administradorService.obtenerPorPeluqueria(peluqueriaId).subscribe({
      next: (data) => {
        this.administradores = data;
        this.cdr.detectChanges();
      },
      error: (err) => {
        console.error('Error al cargar administradores de la sede', err);
        this.administradores = []; // Limpiamos la tabla en caso de error
        this.cdr.detectChanges();
      }
    });
  }

  guardarAdministrador() {
    this.mensajeError = '';

    if (!this.nuevoAdministrador.nombre.trim() || 
        !this.nuevoAdministrador.apellido.trim() || 
        !this.nuevoAdministrador.login.trim() || 
        !this.nuevoAdministrador.password?.trim() ||
        !this.nuevoAdministrador.codigo.trim()) {
      this.mensajeError = "Por favor, completa todos los campos obligatorios.";
      return;
    }

    if (!this.nuevoAdministrador.peluqueriaId) {
      this.mensajeError = "Por favor, selecciona la peluquería a la que pertenece el administrador.";
      return;
    }

    this.administradorService.crear(this.nuevoAdministrador).subscribe({
      next: (res) => {
        this.mensajeExito = 'Administrador registrado exitosamente.';
        this.nuevoAdministrador = this.limpiarFormulario();
        
        // Recargamos la tabla de la peluquería que sigue seleccionada
        if (this.peluqueriaSeleccionada) {
            this.cargarAdministradoresPorPeluqueria(this.peluqueriaSeleccionada.id);
        }
        
        setTimeout(() => this.mensajeExito = '', 3000);
      },
      error: (err) => {
        this.mensajeError = 'Error al crear: ' + (err.error?.error || err.error?.message || 'Servidor no disponible');
      }
    });
  }

  private limpiarFormulario(): AdministradorRequest {
    return {
      login: '',
      password: '',
      email: '',
      codigo: '',
      nombre: '',
      apellido: '',
      telefono: '',
      peluqueriaId: this.peluqueriaSeleccionada ? this.peluqueriaSeleccionada.id : 0 // Mantiene la sede si ya estaba seleccionada
    };
  }
}