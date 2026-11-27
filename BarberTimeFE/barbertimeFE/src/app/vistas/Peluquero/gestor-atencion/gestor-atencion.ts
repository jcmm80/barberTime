import { Component, Input, Output, EventEmitter, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AtencionService } from '../../../services/atencion-services';
import { ClienteService } from '../../../services/cliente-service'; 
import { ServicioService } from '../../../services/servicio-service';
import { PeluqueroService } from '../../../services/peluquero-services';
import { CubiculoService } from '../../../services/cubiculo-services';
import { AuthService } from '../../../services/auth-service'; // 👈 IMPORTACIÓN AÑADIDA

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
  private authService = inject(AuthService); // 👈 INYECCIÓN AÑADIDA

  usuarioActualId: number | null = null; // 👈 VARIABLE AÑADIDA

  pasoActual: number = 1; 
  filtroBusqueda: string = '';
  clienteSeleccionado: any = null;

  clientes: any[] = [];
  clientesFiltrados: any[] = [];
  servicios: any[] = [];
  peluqueros: any[] = [];
  cubiculos: any[] = [];
  detalles: any[] = [];

  ngOnInit() {
    // 👈 OBTENEMOS EL ID DEL USUARIO LOGUEADO
    const session = this.authService.obtenerUsuarioLocal();
    if (session && session.id) {
      this.usuarioActualId = session.id;
    }

    this.cargarCatalogos();
  }

  cargarCatalogos() {
    this.clienteService.obtenerTodos().subscribe(data => {
      this.clientes = data;
      this.clientesFiltrados = data; 
    });
    
    this.servicioService.obtenerPorPeluqueria(this.peluqueriaId).subscribe(data => this.servicios = data);
    this.peluqueroService.obtenerPorPeluqueria(this.peluqueriaId).subscribe(data => this.peluqueros = data);
    this.cubiculoService.obtenerPorPeluqueria(this.peluqueriaId).subscribe(data => this.cubiculos = data);
  }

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
    this.agregarDetalleInicial();
  }

  volverPasoAnterior() {
    this.pasoActual = 1;
    this.clienteSeleccionado = null;
    this.detalles = [];
  }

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
    
    // 1. Validar hora en el pasado (Damos margen de 30 mins para permitir la franja actual)
    const fechaHoraInicio = new Date(`${this.datosCelda.fecha}T${detalle.horaInicio}:00`);
    const ahora = new Date();
    
    // Si la hora es más de 30 minutos atrás, ahí sí bloqueamos
    if (fechaHoraInicio.getTime() < ahora.getTime() - (30 * 60000)) {
      alert('La hora de inicio es demasiado antigua.');
      const ahoraMas5 = new Date();
      ahoraMas5.setMinutes(ahoraMas5.getMinutes() + 5);
      detalle.horaInicio = ahoraMas5.toTimeString().slice(0, 5);
    }

    // 2. Validar secuencia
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

  // 🔥 NUEVA FUNCIÓN: Determina si la cita es para "ahora"
  private esHorarioActual(fecha: string, horaInicio: string): boolean {
    const ahora = new Date();
    const fechaHoraCita = new Date(`${fecha}T${horaInicio}:00`);
    
    // Si no es el mismo día, no es "ahora"
    if (ahora.toDateString() !== fechaHoraCita.toDateString()) return false;

    const diffMinutos = (fechaHoraCita.getTime() - ahora.getTime()) / 60000;
    
    // Consideramos "ahora" si la cita inicia en los próximos 15 min o empezó hace máximo 30 min
    return diffMinutos <= 15 && diffMinutos >= -30;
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
      next: (response) => {
        // 🔥 Verificamos si la cita es para la franja actual
        const iniciarAhora = this.esHorarioActual(this.datosCelda.fecha, this.detalles[0].horaInicio);

        if (iniciarAhora) {
          
          if (this.usuarioActualId == null) {
            alert('Atención creada, pero no se pudo identificar al usuario para iniciarla.');
            this.cerrar.emit(true);
            return;
          }

          // Si es ahora, iniciamos el detalle automáticamente usando el ID que devolvió el backend
          this.atencionService.iniciarDetalle(
            response.id, 
            this.detalles[0].cubiculoId, 
            this.detalles[0].horaInicio + ':00',
            this.usuarioActualId // 👈 CUARTO PARÁMETRO AÑADIDO AQUÍ
          ).subscribe({
            next: () => {
              alert('Atención creada e INICIADA con éxito.');
              this.cerrar.emit(true);
            },
            error: (err) => {
              alert('Atención creada, pero hubo un error al iniciarla automáticamente: ' + (err.error?.message || err.message));
              this.cerrar.emit(true); // Cerramos de todos modos porque la reserva ya se guardó
            }
          });
        } else {
          // Si es futura, simplemente se guarda como reservada (comportamiento normal)
          alert('Atención RESERVADA con éxito para más tarde.');
          this.cerrar.emit(true);
        }
      },
      error: (err) => alert('Error al crear la atención: ' + (err.error?.message || err.message))
    });
  }

  cancelar() {
    this.cerrar.emit(false);
  }
}