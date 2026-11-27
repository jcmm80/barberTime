import { Component, OnInit, inject, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AtencionService } from '../../../services/atencion-services';
import { AtencionResponse } from '../../../modelo/atencion';
import { AuthService } from '../../../services/auth-service';

@Component({
  selector: 'app-gestor-pagos',
  standalone: true, // 🔥 VITAL PARA QUE LAZY LOADING FUNCIONE
  imports: [CommonModule, FormsModule],
  templateUrl: './gestor-pagos.html',
  styleUrls: ['./gestor-pagos.scss']
})
export class GestorPagos implements OnInit {
  private atencionService = inject(AtencionService);
  private authService = inject(AuthService);
  private cdr = inject(ChangeDetectorRef);

  fechaSeleccionada: string = new Date().toISOString().split('T')[0];
  filtroHora: string = '';
  filtroCliente: string = '';

  atenciones: AtencionResponse[] = [];
  atencionesFiltradas: AtencionResponse[] = [];

  atencionSeleccionada: AtencionResponse | null = null;
  peluqueriaId: number = 0;

  ngOnInit() {
    const session = this.authService.obtenerUsuarioLocal();
    if (session && session.peluqueriaId) {
      this.peluqueriaId = session.peluqueriaId;
      this.cargarPendientes();
    }
  }

  cargarPendientes() {
    this.atencionService.obtenerPorEstadoYFecha('PENDIENTE_PAGO', this.fechaSeleccionada).subscribe({
      next: (data) => {
        this.atenciones = data;
        this.aplicarFiltros();
        this.cdr.detectChanges();
      },
      error: (err) => {
        console.error('Error al cargar pagos', err);
      }
    });
  }

  aplicarFiltros() {
    this.atencionesFiltradas = this.atenciones.filter(a => {
      // Validación por si clienteNombre viene nulo
      const nombreCliente = a.clienteNombre || '';
      const matchCliente = nombreCliente.toLowerCase().includes(this.filtroCliente.toLowerCase());
      const matchHora = this.filtroHora ? a.horaFin?.substring(0, 5).includes(this.filtroHora) : true;
      return matchCliente && matchHora;
    });
  }

  seleccionarAtencion(atencion: AtencionResponse) {
    this.atencionSeleccionada = atencion;
  }

  volverAListado() {
    this.atencionSeleccionada = null;
  }

  confirmarPago() {
    if (!this.atencionSeleccionada) return;

    if (confirm('¿Confirmar el pago de esta atención? Se cambiará el estado a FINALIZADA.')) {
      this.atencionService.confirmarPago(this.atencionSeleccionada.id).subscribe({
        next: (atencionActualizada) => {
          this.atencionSeleccionada = atencionActualizada;
          alert('💳 Pago confirmado exitosamente.');
          this.cargarPendientes();
        },
        error: (err) => alert('Error: ' + err.message)
      });
    }
  }

  // Métodos para calcular los totales
  calcularSubtotal(): number {
    if (!this.atencionSeleccionada || !this.atencionSeleccionada.detalles) return 0;
    return this.atencionSeleccionada.detalles.reduce((sum, det) => sum + (det.precio || 0), 0);
  }

  calcularTotal(): number {
    const subtotal = this.calcularSubtotal();
    const descuento = this.atencionSeleccionada?.descuento || 0;
    return subtotal - descuento;
  }

  imprimirFactura() {
    window.print();
  }
}