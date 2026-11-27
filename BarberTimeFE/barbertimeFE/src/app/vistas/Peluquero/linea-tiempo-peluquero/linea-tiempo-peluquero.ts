import { Component, OnInit, inject, ChangeDetectorRef, ViewChild } from '@angular/core';
import { CommonModule } from '@angular/common';
import { PeluqueroService } from '../../../services/peluquero-services';
import { AuthService } from '../../../services/auth-service';
import { AtencionService } from '../../../services/atencion-services';
import { PanelEventos } from '../../Administrador/panel-eventos/panel-eventos';
import { GestorAtencion } from '../../Peluquero/gestor-atencion/gestor-atencion';
import { FinalizarAtencion } from '../finalizar-atencion/finalizar-atencion';

@Component({
  selector: 'app-linea-tiempo-peluquero',
  standalone: true,
  imports: [CommonModule, PanelEventos, GestorAtencion, FinalizarAtencion],
  templateUrl: './linea-tiempo-peluquero.html',
  styleUrls: ['./linea-tiempo-peluquero.scss']
})
export class LineaTiempoPeluquero implements OnInit {
  private peluqueroService = inject(PeluqueroService);
  private authService = inject(AuthService);
  private atencionService = inject(AtencionService);
  private cdr = inject(ChangeDetectorRef);

  peluqueriaId: number = 0;
  usuarioActualId: number | null = null;  // 👈 nuevo

  mostrarModalCrear: boolean = false;
  mostrarModalFinalizar: boolean = false;
  datosCelda: any = null;

  @ViewChild(PanelEventos) panelEventos!: PanelEventos;

  ngOnInit() {
    const session = this.authService.obtenerUsuarioLocal();

    if (session && session.id) {
      this.usuarioActualId = session.id;  // 👈 guardamos el ID

      this.peluqueroService.obtenerPorId(session.id).subscribe({
        next: (data) => {
          this.peluqueriaId = data.peluqueriaId;
          this.cdr.detectChanges();
        },
        error: (err) => console.error('Error obteniendo el peluquero', err)
      });
    }
  }

  onCeldaSeleccionada(event: any) {
    if (event.estado === 'DISPONIBLE') {
      this.datosCelda = event;
      this.mostrarModalCrear = true;
    } 
    else if (event.estado === 'OCUPADO') {
      
      if (event.estadoAtencion === 'RESERVADA') {
        const confirmar = confirm(`¿El cliente ${event.detalle} ha llegado?\n\nSe iniciará el servicio: ${event.servicioNombre}`);
        if (confirmar) {
          if (this.usuarioActualId == null) {
            alert('No se pudo identificar al usuario logueado.');
            return;
          }

          this.atencionService.iniciarDetalle(
            event.atencionId, 
            event.cubiculoId, 
            event.horaInicioServicio,
            this.usuarioActualId   // 👈 cuarto parámetro
          ).subscribe({
            next: () => {
              if (this.panelEventos) this.panelEventos.cargarPanel();
            },
            error: (err) => alert('Error al iniciar la atención: ' + (err.error?.message || err.message))
          });
        }
      } 
      else if (event.estadoAtencion === 'INICIADA') {
        this.datosCelda = event;
        this.mostrarModalFinalizar = true;
      } 
      else if (event.estadoAtencion === 'PENDIENTE_PAGO') {
        alert(`Atención de ${event.detalle}\nServicio: ${event.servicioNombre}\nPeluquero: ${event.peluqueroNombre}\n\n💳 Estado: PENDIENTE DE PAGO`);
      }
    }
  }

  cerrarModal(recargar: boolean) {
    this.mostrarModalCrear = false;
    this.mostrarModalFinalizar = false;
    this.datosCelda = null;
    
    if (recargar && this.panelEventos) {
      this.panelEventos.cargarPanel(); 
    }
  }
}