import { Component, OnInit, inject, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { LicenciaServices, LicenciaRequest, LicenciaResponse } from '../../../services/licencia-services';
import { PeluqueriaService } from '../../../services/peluqueria-services';
import { PeluqueriaResponse } from '../../../modelo/peluqueria';

@Component({
  selector: 'app-gestor-licencias',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './gestor-licencias.html',
  styleUrls: ['./gestor-licencias.scss']
})
export class GestorLicencias implements OnInit {
  private licenciaService = inject(LicenciaServices);
  private peluqueriaService = inject(PeluqueriaService);
  private cdr = inject(ChangeDetectorRef);

  // Búsqueda
  peluquerias: PeluqueriaResponse[] = [];
  peluqueriasFiltradas: PeluqueriaResponse[] = [];
  terminoBusqueda = '';
  peluqueriaSeleccionada: PeluqueriaResponse | null = null;

  // Licencias
  licencias: LicenciaResponse[] = [];
  nuevaLicencia: LicenciaRequest = this.limpiarFormulario();
  licenciaEditandoId: number | null = null;

  mensajeExito = '';
  mensajeError = '';

  ngOnInit(): void {
    this.cargarPeluquerias();
  }

  cargarPeluquerias() {
    this.peluqueriaService.obtenerTodas().subscribe(data => {
      this.peluquerias = data;
      this.peluqueriasFiltradas = data;
      this.cdr.detectChanges();
    });
  }

  filtrarPeluquerias() {
    if (!this.terminoBusqueda.trim()) {
      this.peluqueriasFiltradas = this.peluquerias;
    } else {
      const term = this.terminoBusqueda.toLowerCase();
      this.peluqueriasFiltradas = this.peluquerias.filter(p => 
        p.nombre.toLowerCase().includes(term) || p.ciudad.toLowerCase().includes(term)
      );
    }
  }

  seleccionarPeluqueria(p: PeluqueriaResponse) {
    this.peluqueriaSeleccionada = p;
    this.cargarLicencias(p.id);
  }

  cargarLicencias(peluqueriaId: number) {
    this.licenciaService.obtenerPorPeluqueria(peluqueriaId).subscribe({
      next: (data) => {
        this.licencias = data;
        this.cdr.detectChanges();
      },
      error: (err) => console.error(err)
    });
  }

   guardarLicencia() {
    this.mensajeError = '';
    this.mensajeExito = '';

    // 1. Validar que se haya seleccionado una peluquería
    if (!this.peluqueriaSeleccionada) {
      this.mensajeError = "Debes seleccionar una peluquería en la lista de la derecha.";
      return; // Detiene la ejecución
    }

    // 2. Validar que el código no esté vacío o solo con espacios
    if (!this.nuevaLicencia.codigo || this.nuevaLicencia.codigo.trim() === '') {
      this.mensajeError = "El código de la licencia es obligatorio.";
      return; // Detiene la ejecución
    }

    // 3. Validar fechas (opcional, pero recomendado)
    if (!this.nuevaLicencia.fechaInicio || !this.nuevaLicencia.fechaFin) {
      this.mensajeError = "Las fechas de inicio y fin son obligatorias.";
      return;
    }

    // Asignamos la peluquería al request (por seguridad)
    this.nuevaLicencia.peluqueriaId = this.peluqueriaSeleccionada.id;

    if (this.licenciaEditandoId) {
      // ACTUALIZAR
      this.licenciaService.actualizar(this.licenciaEditandoId, this.nuevaLicencia).subscribe({
        next: () => {
          this.mensajeExito = "Licencia actualizada correctamente.";
          this.resetFormulario();
          this.cargarLicencias(this.peluqueriaSeleccionada!.id);
        },
        error: (err) => {
          // Capturamos el error del backend (por si falla la validación de Java)
          this.mensajeError = err.error?.message || 'Error al actualizar la licencia.';
        }
      });
    } else {
      // CREAR
      this.licenciaService.crear(this.nuevaLicencia).subscribe({
        next: () => {
          this.mensajeExito = "Licencia registrada. Si marcó 'Actual', las anteriores pasaron a 'Anterior'.";
          this.resetFormulario();
          this.cargarLicencias(this.peluqueriaSeleccionada!.id);
        },
        error: (err) => {
          this.mensajeError = err.error?.message || 'Error al crear la licencia.';
        }
      });
    }
  }
  
  editarLicencia(licencia: LicenciaResponse) {
    this.licenciaEditandoId = licencia.id;
    this.nuevaLicencia = {
      codigo: licencia.codigo,
      fechaInicio: licencia.fechaInicio,
      fechaFin: licencia.fechaFin,
      estado: licencia.estado,
      peluqueriaId: licencia.peluqueriaId
    };
  }

  resetFormulario() {
    this.nuevaLicencia = this.limpiarFormulario();
    this.licenciaEditandoId = null;
    setTimeout(() => this.mensajeExito = '', 3000);
  }

  private limpiarFormulario(): LicenciaRequest {
    return {
      codigo: '',
      fechaInicio: new Date().toISOString().split('T')[0],
      fechaFin: new Date().toISOString().split('T')[0],
      estado: 'Actual',
      peluqueriaId: 0
    };
  }
}