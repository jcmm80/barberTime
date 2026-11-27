import { Component, OnInit, inject, ViewChild, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { PanelEventos } from '../panel-eventos/panel-eventos';
import { GestorAtencion } from '../../Componentes/gestor-atencion/gestor-atencion';
import { AuthService } from '../../../services/auth-service';

@Component({
  selector: 'app-linea-tiempo-admin',
  standalone: true,
  imports: [CommonModule, PanelEventos, GestorAtencion],
  templateUrl: './linea-tiempo-admin.html',
  styleUrls: ['./linea-tiempo-admin.scss']
})
export class LineaTiempoAdmin implements OnInit {
  private authService = inject(AuthService);
  private cdr = inject(ChangeDetectorRef);

  peluqueriaId: number = 0;
  
  // Variables para el Modal
  mostrarModal: boolean = false;
  datosCelda: any = null;

  // Referencia para recargar la tabla sin refrescar la página
  @ViewChild(PanelEventos) panelEventos!: PanelEventos;

  ngOnInit() {
    // Para el Administrador, el ID de la peluquería viene directo de su sesión
    const session = this.authService.obtenerUsuarioLocal();
    if (session && session.peluqueriaId) {
      this.peluqueriaId = session.peluqueriaId;
      this.cdr.detectChanges();
    }
  }

  onCeldaSeleccionada(event: any) {
    if (event.estado === 'DISPONIBLE') {
      this.datosCelda = event;
      this.mostrarModal = true;
    } else if (event.estado === 'OCUPADO') {
      alert('Este horario ya está ocupado. Revisa los detalles de la cita.');
    }
  }

  cerrarModal(recargar: boolean) {
    this.mostrarModal = false;
    this.datosCelda = null;
    
    if (recargar && this.panelEventos) {
      this.panelEventos.cargarPanel(); 
    }
  }
}