import { Component, OnInit, inject, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HorarioAtencionService } from '../../../services/horario-atencion-services'; // Ajusta tu ruta
import { HorarioAtencionRequest, HorarioAtencionResponse } from '../../../modelo/horario-atencion'; // Ajusta tu ruta
import { AuthService } from '../../../services/auth-service'; // Ajusta tu ruta

@Component({
  selector: 'app-gestor-horario',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './gestor-horario.html',
  styleUrls: ['./gestor-horario.scss']
})
export class GestorHorario implements OnInit {
  private horarioService = inject(HorarioAtencionService);
  private authService = inject(AuthService);
  private cdr = inject(ChangeDetectorRef);

  peluqueriaId: number = 0;

  // Lista de días de la semana (para los botones)
  diasSemana = [
    { label: 'Lunes', value: 'MONDAY' },
    { label: 'Martes', value: 'TUESDAY' },
    { label: 'Miércoles', value: 'WEDNESDAY' },
    { label: 'Jueves', value: 'THURSDAY' },
    { label: 'Viernes', value: 'FRIDAY' },
    { label: 'Sábado', value: 'SATURDAY' },
    { label: 'Domingo', value: 'SUNDAY' }
  ];

  diaSeleccionado: string = 'MONDAY';

  // Datos
  horarios: HorarioAtencionResponse[] = [];
  nuevoHorario: HorarioAtencionRequest = this.limpiarFormulario();

  mensajeExito = '';
  mensajeError = '';

  ngOnInit() {
    const user = this.authService.obtenerUsuarioLocal();
    this.peluqueriaId = user.peluqueriaId;

    if (this.peluqueriaId) {
      this.cargarHorarios();
    }
  }

  cargarHorarios() {
    this.horarioService.obtenerPorPeluqueria(this.peluqueriaId).subscribe({
      next: (data) => {
        this.horarios = data;
        this.cdr.detectChanges();
      },
      error: (err) => console.error('Error al cargar horarios', err)
    });
  }

  // Cambiar de día (filtra la vista)
  seleccionarDia(dia: string) {
    this.diaSeleccionado = dia;
    this.nuevoHorario.diaSemana = dia;
    // Limpiamos el formulario al cambiar de día
    this.mensajeError = '';
    this.mensajeExito = '';
  }

  // Obtener los horarios del día seleccionado para mostrarlos en el grid
  get horariosDelDia(): HorarioAtencionResponse[] {
    return this.horarios.filter(h => h.diaSemana === this.diaSeleccionado);
  }

  guardarHorario() {
    this.mensajeError = '';
    this.mensajeExito = '';

    if (!this.nuevoHorario.horaApertura || !this.nuevoHorario.horaCierre) {
      this.mensajeError = "Debes seleccionar la hora de apertura y cierre.";
      return;
    }

    if (this.nuevoHorario.horaApertura >= this.nuevoHorario.horaCierre) {
      this.mensajeError = "La hora de apertura debe ser menor a la hora de cierre.";
      return;
    }

    this.nuevoHorario.peluqueriaId = this.peluqueriaId;

    this.horarioService.crear(this.nuevoHorario).subscribe({
      next: (res) => {
        this.mensajeExito = "Horario registrado correctamente.";
        this.cargarHorarios();
        this.nuevoHorario = this.limpiarFormulario();
        this.nuevoHorario.diaSemana = this.diaSeleccionado;

        setTimeout(() => this.mensajeExito = '', 3000);
      },
      error: (err) => {
        console.log("JSON del backend:", err.error); // Para que compruebes en consola que sí llega
        this.mensajeError = err.error?.message || 'Error al registrar. Verifica que no se cruce con otro turno.';
        this.cdr.detectChanges();
      }
    });
  }
  eliminarHorario(id: number) {
    if (confirm('¿Seguro que deseas eliminar este turno?')) {
      this.horarioService.eliminar(id).subscribe({
        next: () => this.cargarHorarios(),
        error: () => this.mensajeError = 'Error al eliminar'
      });
    }
  }

  limpiarFormulario(): HorarioAtencionRequest {
    return {
      diaSemana: this.diaSeleccionado,
      horaApertura: '08:00',
      horaCierre: '12:00',
      activo: true,
      peluqueriaId: 0
    };
  }
}