import { Component, OnInit, inject, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { ServicioRequest, ServicioResponse } from '../../../modelo/servicio';
import { AuthService } from '../../../services/auth-service'; // NUEVO IMPORT

@Component({
  selector: 'app-gestor-servicios',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './gestor-servicios.html',
  styleUrls: ['./gestor-servicios.scss']
})
export class GestorServicios implements OnInit {
  private http = inject(HttpClient);
  private authService = inject(AuthService); // INYECTAMOS EL SERVICIO
  private cdr = inject(ChangeDetectorRef);
  private apiUrl = '/api/servicios';

  peluqueriaId: number = 0;
  servicios: ServicioResponse[] = [];
  nuevoServicio: ServicioRequest = this.limpiarFormulario();
  editandoId: number | null = null;
  
  mensajeExito = '';
  mensajeError = '';

  ngOnInit() {
    // Obtenemos el ID de la peluquería desde el AuthService
    const user = this.authService.obtenerUsuarioLocal();
    this.peluqueriaId = user.peluqueriaId;
    
    if (this.peluqueriaId) {
      this.cargarServicios();
    } else {
      this.mensajeError = "No se encontró una peluquería asignada a este usuario.";
    }
  }

  cargarServicios() {
    if (!this.peluqueriaId) return;
    this.http.get<ServicioResponse[]>(`${this.apiUrl}/peluqueria/${this.peluqueriaId}`).subscribe(data => {
      this.servicios = data;
      this.cdr.detectChanges();
    });
  }

  guardarServicio() {
    if (!this.nuevoServicio.nombre || !this.nuevoServicio.precio) {
      this.mensajeError = "Nombre y Precio son obligatorios.";
      return;
    }

    this.nuevoServicio.peluqueriaId = this.peluqueriaId;

    if (this.editandoId) {
      this.http.put<ServicioResponse>(`${this.apiUrl}/${this.editandoId}`, this.nuevoServicio).subscribe({
        next: () => this.finalizarGuardado('Servicio actualizado'),
        error: () => this.mensajeError = 'Error al actualizar'
      });
    } else {
      this.http.post<ServicioResponse>(this.apiUrl, this.nuevoServicio).subscribe({
        next: () => this.finalizarGuardado('Servicio creado'),
        error: () => this.mensajeError = 'Error al crear'
      });
    }
  }

  finalizarGuardado(msg: string) {
    this.mensajeExito = msg;
    this.nuevoServicio = this.limpiarFormulario();
    this.editandoId = null;
    this.cargarServicios();
    setTimeout(() => this.mensajeExito = '', 3000);
  }

  editar(servicio: ServicioResponse) {
    this.editandoId = servicio.id;
    this.nuevoServicio = {
      nombre: servicio.nombre,
      descripcion: servicio.descripcion,
      precio: servicio.precio,
      duracion: servicio.duracion,
      requiereLavado: servicio.requiereLavado,
      complejidad: 1,
      requiereProductos: false,
      porcentajeComision: 0,
      peluqueriaId: servicio.peluqueriaId
    };
  }

  eliminar(id: number) {
    if (confirm('¿Seguro que deseas eliminar este servicio?')) {
      this.http.delete(`${this.apiUrl}/${id}`).subscribe(() => this.cargarServicios());
    }
  }

  limpiarFormulario(): ServicioRequest {
    return { 
      nombre: '', 
      descripcion: '', 
      precio: 0, 
      duracion: 30, 
      complejidad: 1,
      requiereLavado: false, 
      requiereProductos: false, 
      porcentajeComision: 0,
      peluqueriaId: 0
    };
  }
}