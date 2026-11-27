import { Component, Input, Output, EventEmitter, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AbonoServices } from '../../../services/abono-services';
import { PrestamoResponse } from '../../../modelo/prestamo';
import { AbonoRequest } from '../../../modelo/abono';
import { calcularPlanPagos, CuotaPlan } from '../../../util/plan-pagos.util';

@Component({
  selector: 'app-gestor-abonos',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './gestor-abonos.html',
  styleUrl: './gestor-abonos.scss',
})
export class GestorAbonos implements OnInit {
  @Input() prestamo!: PrestamoResponse;
  @Output() cerrar = new EventEmitter<void>();
  @Output() abonoGuardado = new EventEmitter<void>();

  private abonoService = inject(AbonoServices);

  planPagos: CuotaPlan[] = [];
  cuotaSeleccionada: number | null = null;
  montoAbono = 0;
  saldoActual = 0;
  nuevoSaldo = 0;
  procesando = false;

  ngOnInit() {
    if (this.prestamo) this.calcularProyeccion();
  }

  calcularProyeccion() {
    this.planPagos = calcularPlanPagos(this.prestamo);
    this.saldoActual = this.planPagos.reduce((s, c) => s + c.pendiente, 0);

    const siguiente = this.planPagos.find((c) => c.esSiguiente);
    if (siguiente) this.seleccionarCuota(siguiente);
  }

  seleccionarCuota(cuota: CuotaPlan) {
    if (cuota.pagada) return;
    this.cuotaSeleccionada = cuota.numero;
    this.montoAbono = cuota.pendiente;   // sólo lo que falta (soporta parcial)
    this.nuevoSaldo = this.saldoActual - this.montoAbono;
  }

  trackByCuota(_: number, c: CuotaPlan): number {
    return c.numero;
  }

  guardarAbono() {
    if (!this.cuotaSeleccionada || this.montoAbono <= 0) return;
    this.procesando = true;
    const request: AbonoRequest = {
      prestamoId: this.prestamo.id,
      montoAbono: this.montoAbono,
    };

    this.abonoService.registrarAbono(request).subscribe({
      next: () => {
        this.procesando = false;
        alert('Abono registrado exitosamente');
        this.abonoGuardado.emit();
        this.cerrar.emit();
      },
      error: (err) => {
        this.procesando = false;
        alert('Error al registrar abono: ' + (err.error?.message || err.message));
      },
    });
  }

  cerrarModal() { this.cerrar.emit(); }
}