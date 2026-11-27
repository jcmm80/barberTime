import { Component, OnInit, inject, ChangeDetectorRef, Input, Output, EventEmitter } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms'; 
import { OperacionService } from '../../../services/operacion-service';
import { CubiculoService } from '../../../services/cubiculo-services'; 
import { PanelEventoResponse } from '../../../modelo/panel-evento';
import { AuthService } from '../../../services/auth-service';

@Component({
  selector: 'app-panel-eventos',
  standalone: true,
  imports: [CommonModule, FormsModule], 
  templateUrl: './panel-eventos.html',
  styleUrls: ['./panel-eventos.scss']
})
export class PanelEventos implements OnInit {
  private operacionService = inject(OperacionService);
  private cubiculoService = inject(CubiculoService); 
  private authService = inject(AuthService);
  private cdr = inject(ChangeDetectorRef);

  @Input() peluqueriaIdInput: number = 0;
  @Output() celdaSeleccionada = new EventEmitter<any>();

  fechaSeleccionada: string = new Date().toISOString().split('T')[0];
  
  eventos: PanelEventoResponse[] = [];
  cubiculosUnicos: { id: number, nombre: string }[] = [];
  
  horasDelDia: string[] = [];
  readonly PX_POR_HORA = 80; 
  readonly HORA_APERTURA = 8; 

  ngOnInit() {
    this.generarHoras();
    if (this.peluqueriaIdInput) {
      this.cargarPanel();
    }
  }

  generarHoras() {
    for (let i = 8; i <= 20; i++) {
      this.horasDelDia.push(i.toString().padStart(2, '0') + ':00');
    }
  }

  cargarPanel() {
    if (!this.peluqueriaIdInput) return;

    this.cubiculoService.obtenerPorPeluqueria(this.peluqueriaIdInput).subscribe(cubiculosDB => {
      this.cubiculosUnicos = cubiculosDB.map(c => ({ 
        id: c.id, 
        nombre: c.nombre 
      }));

      this.operacionService.obtenerPanel(this.peluqueriaIdInput, this.fechaSeleccionada).subscribe(data => {
        this.eventos = data;
        this.cdr.detectChanges();
      });
    });
  }

  cambiarDia(dias: number) {
    const partes = this.fechaSeleccionada.split('-');
    const fecha = new Date(Number(partes[0]), Number(partes[1]) - 1, Number(partes[2]));
    
    fecha.setDate(fecha.getDate() + dias);
    
    const year = fecha.getFullYear();
    const month = (fecha.getMonth() + 1).toString().padStart(2, '0');
    const day = fecha.getDate().toString().padStart(2, '0');
    
    this.fechaSeleccionada = `${year}-${month}-${day}`;
    this.cargarPanel();
  }

  calcularEstilo(evento: any) {
    if (!evento.horaInicioServicio || !evento.horaFinServicio) return {};

    const [hInicio, mInicio] = evento.horaInicioServicio.split(':').map(Number);
    const [hFin, mFin] = evento.horaFinServicio.split(':').map(Number);

    const minutosInicio = ((hInicio - this.HORA_APERTURA) * 60) + mInicio;
    const minutosFin = ((hFin - this.HORA_APERTURA) * 60) + mFin;
    const duracionMinutos = minutosFin - minutosInicio;

    const topPx = (minutosInicio / 60) * this.PX_POR_HORA;
    const heightPx = (duracionMinutos / 60) * this.PX_POR_HORA;

    return {
      'top': `${topPx}px`,
      'height': `${heightPx}px`,
      'min-height': '30px' 
    };
  }

  obtenerEventosDeCubiculo(cubiculoId: number) {
    return this.eventos.filter(e => e.cubiculoId === cubiculoId);
  }

  onEventoClick(evento: any) {
    this.celdaSeleccionada.emit({
      cubiculoId: evento.cubiculoId,
      fecha: this.fechaSeleccionada,
      estado: evento.estado,
      estadoAtencion: evento.estadoAtencion,
      atencionId: evento.atencionId,
      detalle: evento.detalle,
      servicioNombre: evento.servicioNombre,
      peluqueroId: evento.peluqueroId,
      peluqueroNombre: evento.peluqueroNombre,
      horaInicioServicio: evento.horaInicioServicio,
      horaFinServicio: evento.horaFinServicio
    });
  }
  
  onEspacioVacioClick(cubiculoId: number, hora: string) {
     this.celdaSeleccionada.emit({
      cubiculoId: cubiculoId,
      fecha: this.fechaSeleccionada,
      estado: 'DISPONIBLE',
      horaInicio: hora
    });
  }
}