import { Component, OnInit, inject, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { PrestamoService } from '../../../services/prestamo-service';
import { AuthService } from '../../../services/auth-service';
import { PrestamoRequest, PrestamoResponse, CuotaProyeccion } from '../../../modelo/prestamo';
import { calcularPlanPagos, CuotaPlan } from '../../../util/plan-pagos.util';

@Component({
  selector: 'app-prestamos',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './prestamos.html',
  styleUrls: ['./prestamos.scss'],
})
export class Prestamos implements OnInit {
  private prestamoService = inject(PrestamoService);
  private authService = inject(AuthService);
  private cdr = inject(ChangeDetectorRef);

  peluqueroId: number = 0;
  prestamos: PrestamoResponse[] = [];

  mostrarFormulario = false;
  nuevoPrestamo = this.resetFormulario();
  planPagos: CuotaProyeccion[] = [];

  // Modal de anulación
  mostrarConfirmacion = false;
  prestamoSeleccionado: PrestamoResponse | null = null;
  procesandoAnulacion = false;

  // 🔥 Expansión de cuotas
  prestamoExpandidoId: number | null = null;
  private planesCache = new Map<number, CuotaPlan[]>();

  ngOnInit() {
    const session = this.authService.obtenerUsuarioLocal();
    if (session && session.id) {
      this.peluqueroId = session.id;
      this.cargarPrestamos();
    }
  }

  cargarPrestamos() {
    this.prestamoService.obtenerPorPeluquero(this.peluqueroId).subscribe({
      next: (data) => {
        this.prestamos = data;
        this.planesCache.clear(); // invalida planes cacheados
        this.cdr.detectChanges();
      },
      error: (err) => console.error('Error cargando préstamos', err),
    });
  }

  toggleFormulario() {
    this.mostrarFormulario = !this.mostrarFormulario;
    if (!this.mostrarFormulario) {
      this.nuevoPrestamo = this.resetFormulario();
      this.planPagos = [];
    }
  }

  calcularProyeccion() {
    this.planPagos = [];
    const monto = this.nuevoPrestamo.montoTotal;
    const cuotas = this.nuevoPrestamo.numeroCuotas;

    if (monto > 0 && cuotas > 0) {
      const valorCuota = monto / cuotas;
      let saldo = monto;

      for (let i = 1; i <= cuotas; i++) {
        saldo -= valorCuota;
        if (i === cuotas) saldo = 0;

        this.planPagos.push({
          numero: i,
          valor: valorCuota,
          saldoRestante: Math.max(0, saldo),
        });
      }
    }
  }

  guardarPrestamo() {
    if (this.nuevoPrestamo.montoTotal <= 0 || this.nuevoPrestamo.numeroCuotas <= 0) {
      alert('Por favor ingrese un monto y cuotas válidas');
      return;
    }
    this.nuevoPrestamo.empleadoId = this.peluqueroId;

    this.prestamoService.crearPrestamo(this.nuevoPrestamo).subscribe({
      next: () => {
        alert('Solicitud de préstamo enviada correctamente');
        this.toggleFormulario();
        this.cargarPrestamos();
      },
      error: (err) => alert('Error al solicitar préstamo: ' + err.message),
    });
  }

  imprimirProyeccion() {
    window.print();
  }

  // --- Expansión de cuotas ---
  toggleDetalle(p: PrestamoResponse) {
    this.prestamoExpandidoId = this.prestamoExpandidoId === p.id ? null : p.id;
  }

  getPlan(p: PrestamoResponse): CuotaPlan[] {
    let plan = this.planesCache.get(p.id);
    if (!plan) {
      plan = calcularPlanPagos(p);
      this.planesCache.set(p.id, plan);
    }
    return plan;
  }

  cuotasPagadas(p: PrestamoResponse): number {
    return this.getPlan(p).filter((c) => c.pagada).length;
  }

  abonadoTotal(p: PrestamoResponse): number {
    return this.getPlan(p).reduce((s, c) => s + c.pagado, 0);
  }

  saldoPendiente(p: PrestamoResponse): number {
    return this.getPlan(p).reduce((s, c) => s + c.pendiente, 0);
  }

  progresoPago(p: PrestamoResponse): number {
    const total = p.montoTotal || 0;
    if (total <= 0) return 0;
    const pagado = total - this.saldoPendiente(p);
    return Math.max(0, Math.min(100, (pagado / total) * 100));
  }

  // --- trackBy ---
  trackByPrestamoId(_: number, p: PrestamoResponse): number {
    return p.id;
  }
  trackByCuota(_: number, c: CuotaPlan): number {
    return c.numero;
  }
  trackByProyeccion(_: number, c: CuotaProyeccion): number {
    return c.numero;
  }

  // --- Anulación ---
  abrirConfirmacion(prestamo: PrestamoResponse) {
    this.prestamoSeleccionado = prestamo;
    this.mostrarConfirmacion = true;
  }

  cerrarConfirmacion() {
    this.mostrarConfirmacion = false;
    this.prestamoSeleccionado = null;
  }

  confirmarAnulacion() {
    if (!this.prestamoSeleccionado?.id) return;

    this.procesandoAnulacion = true;
    this.prestamoService.anularPrestamo(this.prestamoSeleccionado.id).subscribe({
      next: () => {
        this.procesandoAnulacion = false;
        this.cerrarConfirmacion();
        alert('Préstamo anulado correctamente');
        this.cargarPrestamos();
      },
      error: (err) => {
        this.procesandoAnulacion = false;
        alert('Error al anular el préstamo: ' + (err.error?.message || err.message));
      },
    });
  }

  private resetFormulario(): PrestamoRequest {
    return {
      empleadoId: 0,
      metodoEntrega: 'Efectivo',
      concepto: '',
      montoTotal: 0,
      numeroCuotas: 1,
    };
  }
}