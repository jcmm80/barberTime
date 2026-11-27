import { Component, Input, Output, EventEmitter, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AtencionService } from '../../../services/atencion-services';
import { ClienteService } from '../../../services/cliente-service'; 
import { ServicioService } from '../../../services/servicio-service';
import { PeluqueroService } from '../../../services/peluquero-services';
import { CubiculoService } from '../../../services/cubiculo-services';

@Component({
  selector: 'app-gestor-atencion',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './gestor-atencion.html',
  styleUrls: ['./gestor-atencion.scss']
})
export class GestorAtencion implements OnInit {
  @Input() datosCelda: any;
  @Input() peluqueriaId!: number;
  @Output() cerrar = new EventEmitter<boolean>();

  private atencionService = inject(AtencionService);
  private clienteService = inject(ClienteService);
  private servicioService = inject(ServicioService);
  private peluqueroService = inject(PeluqueroService);
  private cubiculoService = inject(CubiculoService);

  // Control de Pasos
  pasoActual: number = 1; 
  filtroBusqueda: string = '';
  clienteSeleccionado: any = null;

  // Listas
  clientes: any[] = [];
  clientesFiltrados: any[] = [];
  servicios: any[] = [];
  peluqueros: any[] = [];
  cubiculos: any[] = [];

  // Detalles
  detalles: any[] = [];

  ngOnInit() {
    this.cargarCatalogos();
  }

  cargarCatalogos() {
    // Cambiamos obtenerPorPeluqueria por obtenerTodos()
    this.clienteService.obtenerTodos().subscribe(data => {
      this.clientes = data;
      this.clientesFiltrados = data; 
    });
    
    // Los servicios, peluqueros y cubículos SÍ siguen perteneciendo a la peluquería
    this.servicioService.obtenerPorPeluqueria(this.peluqueriaId).subscribe(data => this.servicios = data);
    this.peluqueroService.obtenerPorPeluqueria(this.peluqueriaId).subscribe(data => this.peluqueros = data);
    this.cubiculoService.obtenerPorPeluqueria(this.peluqueriaId).subscribe(data => this.cubiculos = data);
  }

  // --- LÓGICA PASO 1: BÚSQUEDA ---
  filtrarClientes() {
    if (!this.filtroBusqueda) {
      this.clientesFiltrados = [...this.clientes];
      return;
    }
    const busqueda = this.filtroBusqueda.toLowerCase();
    this.clientesFiltrados = this.clientes.filter(c => 
      c.nombre.toLowerCase().includes(busqueda) || 
      c.apellido.toLowerCase().includes(busqueda) ||
      (c.identificacion && c.identificacion.toLowerCase().includes(busqueda))
    );
  }

  seleccionarCliente(cliente: any) {
    this.clienteSeleccionado = cliente;
    this.pasoActual = 2;
    this.agregarDetalleInicial(); // Inicializamos el primer detalle al pasar al paso 2
  }

  volverPasoAnterior() {
    this.pasoActual = 1;
    this.clienteSeleccionado = null;
    this.detalles = [];
  }

  // --- LÓGICA PASO 2: DETALLES ---
  agregarDetalleInicial() {
    this.detalles = [{
      servicioId: null,
      peluqueroId: null,
      cubiculoId: this.datosCelda.cubiculoId,
      horaInicio: this.datosCelda.horaInicio,
      horaFin: this.datosCelda.horaInicio,
      duracion: 0
    }];
  }

  agregarDetalle() {
    const ultimoDetalle = this.detalles[this.detalles.length - 1];
    
    // La nueva hora de inicio sugerida es la hora fin del detalle anterior
    const horaInicioSugerida = ultimoDetalle && ultimoDetalle.horaFin 
      ? ultimoDetalle.horaFin 
      : this.datosCelda.horaInicio;

    this.detalles.push({
      servicioId: null,
      peluqueroId: null,
      cubiculoId: null,
      horaInicio: horaInicioSugerida,
      horaFin: horaInicioSugerida,
      duracion: 0
    });
  }

  eliminarDetalle(index: number) {
    if (this.detalles.length > 1) {
      this.detalles.splice(index, 1);
    }
  }

  onServicioChange(index: number) {
    const detalle = this.detalles[index];
    const servicio = this.servicios.find(s => s.id === detalle.servicioId);
    
    // 1. Validar hora en el pasado
    const fechaHoraInicio = new Date(`${this.datosCelda.fecha}T${detalle.horaInicio}:00`);
    if (fechaHoraInicio < new Date()) {
      alert('La hora de inicio no puede ser anterior a la hora actual.');
      // Sugerimos la hora actual + 5 minutos
      const ahoraMas5 = new Date();
      ahoraMas5.setMinutes(ahoraMas5.getMinutes() + 5);
      detalle.horaInicio = ahoraMas5.toTimeString().slice(0, 5);
    }

    // 2. Validar secuencia cronológica con el detalle anterior
    if (index > 0) {
      const detalleAnterior = this.detalles[index - 1];
      if (detalle.horaInicio < detalleAnterior.horaFin) {
        alert('El servicio no puede iniciar antes de que termine el servicio anterior.');
        detalle.horaInicio = detalleAnterior.horaFin;
      }
    }

    // 3. Calcular hora de fin
    if (servicio && detalle.horaInicio) {
      detalle.duracion = servicio.duracion;
      detalle.horaFin = this.sumarMinutos(detalle.horaInicio, servicio.duracion);
    }
  }

  sumarMinutos(horaStr: string, minutos: number): string {
    if (!horaStr) return horaStr;
    const [horas, mins] = horaStr.split(':').map(Number);
    const date = new Date();
    date.setHours(horas, mins + minutos, 0);
    
    const h = date.getHours().toString().padStart(2, '0');
    const m = date.getMinutes().toString().padStart(2, '0');
    return `${h}:${m}`;
  }

  guardarAtencion() {
    if (!this.clienteSeleccionado) {
      alert('Debe seleccionar un cliente');
      return;
    }
    if (this.detalles.some(d => !d.servicioId || !d.cubiculoId)) {
      alert('Todos los servicios deben tener un cubículo y servicio asignado.');
      return;
    }

    const request = {
      fecha: this.datosCelda.fecha,
      horaInicio: this.detalles[0].horaInicio + ':00',
      clienteId: this.clienteSeleccionado.id,
      peluqueriaId: this.peluqueriaId,
      detalles: this.detalles.map(d => ({
        servicioId: d.servicioId,
        peluqueroId: d.peluqueroId,
        cubiculoId: d.cubiculoId,
        horaInicio: d.horaInicio + ':00',
        horaFin: d.horaFin + ':00'
      }))
    };

    this.atencionService.crearAtencion(request).subscribe({
      next: () => {
        alert('Atención creada con éxito. Se ha enviado la confirmación al cliente.');
        this.cerrar.emit(true);
      },
      error: (err) => alert('Error al crear la atención: ' + err.message)
    });
  }

  cancelar() {
    this.cerrar.emit(false);
  }
}