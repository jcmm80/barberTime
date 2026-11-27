import { Component, OnInit, inject, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { CubiculoRequest, CubiculoResponse } from '../../../modelo/cubiculo';
import { AuthService } from '../../../services/auth-service'; // NUEVO IMPORT

@Component({
  selector: 'app-gestor-cubiculos',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './gestor-cubiculos.html',
  styleUrls: ['./gestor-cubiculos.scss']
})
export class GestorCubiculos implements OnInit {
  private http = inject(HttpClient);
  private authService = inject(AuthService); // INYECTAMOS EL SERVICIO
  private cdr = inject(ChangeDetectorRef);
  private apiUrl = '/api/cubiculos';

  peluqueriaId: number = 0;
  cubiculos: CubiculoResponse[] = [];
  nuevoCubiculo: CubiculoRequest = this.limpiarFormulario();
  editandoId: number | null = null;
  
  mensajeExito = '';
  mensajeError = '';

  ngOnInit() {
    // Obtenemos el ID desde el AuthService
    const user = this.authService.obtenerUsuarioLocal();
    this.peluqueriaId = user.peluqueriaId;
    
    if (this.peluqueriaId) {
      this.cargarCubiculos();
    } else {
      this.mensajeError = "No se encontró una peluquería asignada a este usuario.";
    }
  }

  cargarCubiculos() {
    if (!this.peluqueriaId) return;
    this.http.get<CubiculoResponse[]>(`${this.apiUrl}/peluqueria/${this.peluqueriaId}`).subscribe(data => {
      this.cubiculos = data;
      this.cdr.detectChanges();
    });
  }

  guardarCubiculo() {
    if (!this.nuevoCubiculo.codigo || !this.nuevoCubiculo.nombre) {
      this.mensajeError = "El código y el nombre son obligatorios.";
      return;
    }

    this.nuevoCubiculo.peluqueriaId = this.peluqueriaId;

    if (this.editandoId) {
      this.mensajeError = "La edición completa de cubículos no está implementada en el backend (solo cambio de estado).";
      return;
    } else {
      this.http.post<CubiculoResponse>(this.apiUrl, this.nuevoCubiculo).subscribe({
        next: () => this.finalizarGuardado('Cubículo creado'),
        error: () => this.mensajeError = 'Error al crear'
      });
    }
  }

  cambiarEstado(cubiculo: CubiculoResponse, nuevoEstado: string) {
    this.http.patch<CubiculoResponse>(`${this.apiUrl}/${cubiculo.id}/estado?nuevoEstado=${nuevoEstado}`, {}).subscribe({
      next: () => {
        this.mensajeExito = 'Estado actualizado';
        this.cargarCubiculos();
      },
      error: () => this.mensajeError = 'Error al cambiar estado'
    });
  }

  editar(cubiculo: CubiculoResponse) {
    this.editandoId = cubiculo.id;
    this.nuevoCubiculo = {
      codigo: cubiculo.codigo,
      tipo: cubiculo.tipo,
      tieneEspejo: cubiculo.tieneEspejo,
      tieneLavacabezas: cubiculo.tieneLavacabezas,
      nombre: cubiculo.nombre,
      estado: cubiculo.estado,
      peluqueriaId: cubiculo.peluqueriaId
    };
  }

  finalizarGuardado(msg: string) {
    this.mensajeExito = msg;
    this.nuevoCubiculo = this.limpiarFormulario();
    this.editandoId = null;
    this.cargarCubiculos();
    setTimeout(() => this.mensajeExito = '', 3000);
  }

  eliminar(id: number) {
    if (confirm('¿Seguro que deseas eliminar este cubículo?')) {
      this.http.delete(`${this.apiUrl}/${id}`).subscribe(() => this.cargarCubiculos());
    }
  }

  limpiarFormulario(): CubiculoRequest {
    return { 
      codigo: '', 
      tipo: 'Estándar', 
      tieneEspejo: true, 
      tieneLavacabezas: false, 
      nombre: '', 
      estado: 'Disponible',
      peluqueriaId: 0
    };
  }
}