import { Component, OnInit, inject, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { forkJoin } from 'rxjs';
import { AgendaService } from '../../../services/agenda-services';
import { CubiculoService } from '../../../services/cubiculo-services';
import { AuthService } from '../../../services/auth-service';
import { AgendaRequest, AgendaResponse } from '../../../modelo/agenda';
import { CubiculoResponse } from '../../../modelo/cubiculo';

@Component({
  selector: 'app-gestor-agenda-cubiculo',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './gestor-agenda-cubiculo.html',
  styleUrls: ['./gestor-agenda-cubiculo.scss']
})
export class GestorAgendaCubiculo implements OnInit {
  private agendaService = inject(AgendaService);
  private cubiculoService = inject(CubiculoService);
  private authService = inject(AuthService);
  private cdr = inject(ChangeDetectorRef);

  peluqueriaId: number = 0;
  
  // Listas
  cubiculos: CubiculoResponse[] = [];
  agendas: AgendaResponse[] = [];
  
  // Selección múltiple
  cubiculosSeleccionados: number[] = [];

  // Formulario
  nuevaAgenda = {
    fecha: new Date().toISOString().split('T')[0],
    horaInicio: '12:00',
    horaFin: '14:00',
    motivo: 'Mantenimiento'
  };

  // Filtros de la tabla
  filtroFecha: string = new Date().toISOString().split('T')[0];
  filtroCubiculoId: number = 0; // 0 significa "Todos"

  mensajeExito = '';
  mensajeError = '';

  ngOnInit() {
    const user = this.authService.obtenerUsuarioLocal();
    this.peluqueriaId = user.peluqueriaId;

    if (this.peluqueriaId) {
      this.cargarCubiculos();
      this.cargarAgendas();
    }
  }

  cargarCubiculos() {
    this.cubiculoService.obtenerPorPeluqueria(this.peluqueriaId).subscribe({
      next: (data) => {
        this.cubiculos = data;
        this.cdr.detectChanges();
      },
      error: (err) => console.error('Error cargando cubículos', err)
    });
  }

  cargarAgendas() {
    this.agendaService.obtenerPorPeluqueriaYFecha(this.peluqueriaId, this.filtroFecha).subscribe({
      next: (data) => {
        this.agendas = data;
        this.cdr.detectChanges();
      },
      error: (err) => console.error('Error cargando agendas', err)
    });
  }

  // Lógica de selección de cubículos
  toggleCubiculo(id: number) {
    const index = this.cubiculosSeleccionados.indexOf(id);
    if (index > -1) {
      this.cubiculosSeleccionados.splice(index, 1); // Lo quitamos
    } else {
      this.cubiculosSeleccionados.push(id); // Lo agregamos
    }
  }

  isCubiculoSeleccionado(id: number): boolean {
    return this.cubiculosSeleccionados.includes(id);
  }

  seleccionarTodos() {
    if (this.cubiculosSeleccionados.length === this.cubiculos.length) {
      this.cubiculosSeleccionados = []; // Deseleccionar todos
    } else {
      this.cubiculosSeleccionados = this.cubiculos.map(c => c.id); // Seleccionar todos
    }
  }

  // Guardar la agenda para todos los cubículos seleccionados
  guardarAgenda() {
    this.mensajeError = '';
    this.mensajeExito = '';

    if (this.cubiculosSeleccionados.length === 0) {
      this.mensajeError = "Debes seleccionar al menos un cubículo.";
      return;
    }

    if (!this.nuevaAgenda.horaInicio || !this.nuevaAgenda.horaFin) {
      this.mensajeError = "Debes seleccionar las horas de inicio y fin.";
      return;
    }

    if (this.nuevaAgenda.horaInicio >= this.nuevaAgenda.horaFin) {
      this.mensajeError = "La hora de inicio debe ser menor a la hora de fin.";
      return;
    }

    // Creamos un arreglo de peticiones (una por cada cubículo)
    const peticiones = this.cubiculosSeleccionados.map(cubId => {
      const request: AgendaRequest = {
        cubiculoId: cubId,
        fecha: this.nuevaAgenda.fecha,
        horaInicio: this.nuevaAgenda.horaInicio + ':00', // Le agregamos los segundos
        horaFin: this.nuevaAgenda.horaFin + ':00',
        motivo: this.nuevaAgenda.motivo
      };
      return this.agendaService.crear(request);
    });

    // forkJoin ejecuta todas las peticiones en paralelo y espera a que terminen
    forkJoin(peticiones).subscribe({
      next: () => {
        this.mensajeExito = `Agenda creada para ${this.cubiculosSeleccionados.length} cubículo(s).`;
        this.cubiculosSeleccionados = []; // Limpiamos selección
        this.cargarAgendas(); // Recargamos la tabla
        setTimeout(() => this.mensajeExito = '', 3000);
        this.cdr.detectChanges();
      },
      error: (err) => {
        // Si alguna falla (por cruce de horario), mostramos el error
        this.mensajeError = err.error?.message || 'Error al crear la agenda. Verifica que no se cruce.';
        this.cdr.detectChanges();
      }
    });
  }

  eliminarAgenda(id: number) {
    if (confirm('¿Seguro que deseas eliminar esta agenda?')) {
      this.agendaService.eliminar(id).subscribe({
        next: () => this.cargarAgendas(),
        error: () => this.mensajeError = 'Error al eliminar'
      });
    }
  }

  // Filtro de la tabla
  get agendasFiltradas(): AgendaResponse[] {
    if (this.filtroCubiculoId === 0) {
      return this.agendas;
    }
    return this.agendas.filter(a => a.cubiculoId === Number(this.filtroCubiculoId));
  }
}