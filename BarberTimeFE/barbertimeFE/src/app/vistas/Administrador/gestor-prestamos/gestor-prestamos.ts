import { Component, OnInit, inject, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { PrestamoService } from '../../../services/prestamo-service';
import { PrestamoResponse } from '../../../modelo/prestamo';
import { GestorAbonos } from '../gestor-abonos/gestor-abonos';
import { calcularPlanPagos, CuotaPlan } from '../../../util/plan-pagos.util';

interface Tab {
  id: string;
  label: string;
}

@Component({
  selector: 'app-gestor-prestamos',
  standalone: true,
  imports: [CommonModule, GestorAbonos],
  templateUrl: './gestor-prestamos.html',
  styleUrl: './gestor-prestamos.scss',
})
export class GestorPrestamos implements OnInit {
  private prestamoService = inject(PrestamoService);
  private cdr = inject(ChangeDetectorRef);

  prestamos: PrestamoResponse[] = [];
  tabActiva: string = 'SOLICITADO';

  // Modal Aprobar/Rechazar
  mostrarModal = false;
  accionSeleccionada: 'APROBAR' | 'RECHAZAR' | null = null;
  prestamoSeleccionado: PrestamoResponse | null = null;
  procesando = false;

  // Modal Abonos
  mostrarModalAbono = false;
  prestamoParaAbono: PrestamoResponse | null = null;

  // Expansión de cuotas
  prestamoExpandidoId: number | null = null;
  private planesCache = new Map<number, CuotaPlan[]>();
  private conteosPorEstado = new Map<string, number>();

  tabs: Tab[] = [
    { id: 'SOLICITADO', label: 'Solicitudes Nuevas' },
    { id: 'ACTIVO',    label: 'Préstamos Activos' },
    { id: 'RECHAZADO', label: 'Rechazados' },
    { id: 'SALDADO',   label: 'Saldados' },
    { id: 'ANULADO',   label: 'Anulados' },
  ];

  ngOnInit() {
    this.cargarPrestamos();
  }

  cargarPrestamos() {
    this.prestamoService.obtenerTodos().subscribe({
      next: (data) => {
        this.prestamos = data.sort(
          (a, b) => new Date(b.fechaPrestamo).getTime() - new Date(a.fechaPrestamo).getTime()
        );
        this.planesCache.clear();        // invalida planes
        this.recalcularConteos();        // refresca badges de tabs
        this.cdr.detectChanges();
      },
      error: (err) => console.error('Error cargando préstamos', err),
    });
  }

  private recalcularConteos() {
    this.conteosPorEstado.clear();
    for (const p of this.prestamos) {
      this.conteosPorEstado.set(p.estado, (this.conteosPorEstado.get(p.estado) ?? 0) + 1);
    }
  }

  contarPorEstado(estado: string): number {
    return this.conteosPorEstado.get(estado) ?? 0;
  }

  get prestamosFiltrados(): PrestamoResponse[] {
    return this.prestamos.filter((p) => p.estado === this.tabActiva);
  }

  cambiarTab(tabId: string) {
    this.tabActiva = tabId;
    this.prestamoExpandidoId = null;
  }

  // --- trackBy (rendimiento) ---
  trackByTabId(_: number, tab: Tab): string {
    return tab.id;
  }
  trackByPrestamoId(_: number, p: PrestamoResponse): number {
    return p.id;
  }
  trackByCuotaNumero(_: number, c: CuotaPlan): number {
    return c.numero;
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

  // --- Aprobar / Rechazar ---
  abrirModal(prestamo: PrestamoResponse, accion: 'APROBAR' | 'RECHAZAR') {
    this.prestamoSeleccionado = prestamo;
    this.accionSeleccionada = accion;
    this.mostrarModal = true;
  }

  cerrarModal() {
    this.mostrarModal = false;
    this.prestamoSeleccionado = null;
    this.accionSeleccionada = null;
  }

  confirmarAccion() {
    if (!this.prestamoSeleccionado || !this.accionSeleccionada) return;
    this.procesando = true;
    const id = this.prestamoSeleccionado.id;

    const peticion$ =
      this.accionSeleccionada === 'APROBAR'
        ? this.prestamoService.aprobarPrestamo(id)
        : this.prestamoService.rechazarPrestamo(id);

    peticion$.subscribe({
      next: () => {
        this.procesando = false;
        this.cerrarModal();
        alert(`Préstamo ${this.accionSeleccionada === 'APROBAR' ? 'aprobado' : 'rechazado'} correctamente`);
        this.cargarPrestamos();
      },
      error: (err) => {
        this.procesando = false;
        alert('Error: ' + (err.error?.message || err.message));
      },
    });
  }

  // --- Abonos ---
  abrirModalAbono(prestamo: PrestamoResponse) {
    this.prestamoParaAbono = prestamo;
    this.mostrarModalAbono = true;
  }

  cerrarModalAbono() {
    this.mostrarModalAbono = false;
    this.prestamoParaAbono = null;
  }

  onAbonoGuardado() {
    this.cargarPrestamos();
  }
}