import { Component, Input, Output, EventEmitter, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AtencionService } from '../../../services/atencion-services';

@Component({
  selector: 'app-finalizar-atencion',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './finalizar-atencion.html',
  styleUrls: ['./finalizar-atencion.scss']
})
export class FinalizarAtencion {
  private atencionService = inject(AtencionService);

  @Input() datosAtencion: any = null;
  @Input() usuarioActualId: number | null = null;   
  @Output() cerrar = new EventEmitter<boolean>();

  procesando: boolean = false;
  errorMensaje: string | null = null;

  /** true si el usuario logueado es quien inició la atención */
  get esMismoPeluquero(): boolean {
    // Si no hay datos o no sabemos quién es el usuario, bloqueamos
    if (!this.datosAtencion || this.usuarioActualId == null) return false;
    
    // Comparamos los IDs numéricos
    return Number(this.datosAtencion.peluqueroId) === Number(this.usuarioActualId);
  }

  confirmarFinalizacion() {
    this.errorMensaje = null;

    if (!this.datosAtencion || !this.datosAtencion.atencionId) return;
    if (this.usuarioActualId == null) {
      this.errorMensaje = 'No se pudo identificar al usuario actual.';
      return;
    }

    if (!this.esMismoPeluquero) {
      this.errorMensaje = 'Solo el peluquero que inició la atención puede finalizarla.';
      return;
    }

    this.procesando = true;

    const horaExacta = this.datosAtencion.horaInicioServicio || this.datosAtencion.horaInicio;

    this.atencionService.finalizarDetalle(
      this.datosAtencion.atencionId,
      this.datosAtencion.cubiculoId,
      horaExacta,
      this.usuarioActualId
    ).subscribe({
      next: () => {
        this.procesando = false;
        this.cerrar.emit(true); 
      },
      error: (err) => {
        this.procesando = false;
        this.errorMensaje =
          err?.error?.message ||
          err?.error?.error ||
          'No se pudo finalizar el servicio.';
        console.error('Error al finalizar el servicio:', err);
      }
    });
  }

  cancelar() {
    this.cerrar.emit(false); 
  }
}