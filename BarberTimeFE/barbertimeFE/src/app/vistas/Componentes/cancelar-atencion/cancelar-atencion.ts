import { Component, inject, ChangeDetectorRef, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators, FormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { forkJoin } from 'rxjs';
import { AtencionService } from '../../../services/atencion-services';
import { AtencionResponse } from '../../../modelo/atencion';

@Component({
  selector: 'app-cancelar-atencion',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, FormsModule],
  styleUrl: './cancelar-atencion.scss',
  templateUrl: './cancelar-atencion.html',
})
export class CancelarAtencion implements OnInit {
  private atencionService = inject(AtencionService);
  private fb = inject(FormBuilder);
  private cdr = inject(ChangeDetectorRef);

  fechaSeleccionada: string = '';
  atencionesReservadas: AtencionResponse[] = [];
  atencionesCanceladas: AtencionResponse[] = [];
  
  atencionSeleccionada: AtencionResponse | null = null;
  cargando: boolean = false;
  mensajeExito: string = '';
  mensajeError: string = '';

  cancelacionForm: FormGroup = this.fb.group({
    motivo: ['', [Validators.required, Validators.minLength(5)]]
  });

  // 🔥 1. Al inicializar el componente, cargamos la fecha de hoy automáticamente
  ngOnInit() {
    this.establecerFechaHoy();
  }

  establecerFechaHoy() {
    const hoy = new Date();
    const year = hoy.getFullYear();
    const month = String(hoy.getMonth() + 1).padStart(2, '0');
    const day = String(hoy.getDate()).padStart(2, '0');
    
    // Formato YYYY-MM-DD requerido por el input date
    this.fechaSeleccionada = `${year}-${month}-${day}`;
    
    // Disparamos la búsqueda automáticamente
    this.buscarAtenciones();
  }

  buscarAtenciones() {
    if (!this.fechaSeleccionada) return;

    this.cargando = true;
    this.atencionSeleccionada = null;
    this.mensajeExito = '';
    this.mensajeError = '';

    forkJoin({
      reservadas: this.atencionService.obtenerPorEstadoYFecha('RESERVADA', this.fechaSeleccionada),
      canceladas: this.atencionService.obtenerPorEstadoYFecha('CANCELADA', this.fechaSeleccionada)
    }).subscribe({
      next: (result) => {
        this.atencionesReservadas = result.reservadas;
        this.atencionesCanceladas = result.canceladas;
        this.cargando = false;
        this.cdr.detectChanges(); 
      },
      error: (err: HttpErrorResponse) => {
        this.mensajeError = err.error?.message || 'Error al cargar las atenciones.';
        this.cargando = false;
        this.cdr.detectChanges();
      }
    });
  }

  seleccionarAtencion(atencion: AtencionResponse) {
    this.atencionSeleccionada = atencion;
    this.cancelacionForm.reset();
    this.mensajeExito = '';
    this.mensajeError = '';
  }

  confirmarCancelacion() {
    if (this.cancelacionForm.invalid || !this.atencionSeleccionada) return;

    this.cargando = true;
    const motivo = this.cancelacionForm.value.motivo;
    const usuarioId = 1; 

    this.atencionService.cancelarAtencion(this.atencionSeleccionada.id, motivo, usuarioId).subscribe({
      next: () => {
        this.mensajeExito = 'Atención cancelada con éxito.';
        this.cargando = false;
        this.atencionSeleccionada = null;
        
        // Recargamos las listas para que la atención pase a la sección de canceladas
        this.buscarAtenciones(); 
      },
      error: (err: HttpErrorResponse) => {
        this.mensajeError = err.error?.message || 'Error al cancelar la atención.';
        this.cargando = false;
        this.cdr.detectChanges();
      }
    });
  }

  cerrarDetalle() {
    this.atencionSeleccionada = null;
  }
}