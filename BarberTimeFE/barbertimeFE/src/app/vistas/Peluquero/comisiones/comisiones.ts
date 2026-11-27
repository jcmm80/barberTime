import { Component, OnInit, inject, ChangeDetectorRef } from '@angular/core';
import { CommonModule, DatePipe, CurrencyPipe } from '@angular/common'; // <-- Agregado CurrencyPipe
import { AtencionService } from '../../../services/atencion-services';
import { PeluqueroService } from '../../../services/peluquero-services';
import { AuthService } from '../../../services/auth-service';
import { AtencionResponse } from '../../../modelo/atencion';
import { PeluqueroResponse } from '../../../modelo/peluquero';

interface ResumenDia {
  fecha: string;
  totalAtenciones: number;
  totalComision: number;
  atenciones: AtencionResponse[];
}

@Component({
  selector: 'app-comisiones',
  standalone: true,
  imports: [CommonModule, DatePipe, CurrencyPipe], // <-- Agregado CurrencyPipe aquí
  templateUrl: './comisiones.html',
  styleUrls: ['./comisiones.scss']
})
export class Comisiones implements OnInit {
  private atencionService = inject(AtencionService);
  private peluqueroService = inject(PeluqueroService);
  private authService = inject(AuthService);
  private cdr = inject(ChangeDetectorRef);

  peluqueroId: number = 0;
  comisionPorcentaje: number = 0;
  nombrePeluquero: string = '';

  resumenDias: ResumenDia[] = [];
  diaSeleccionado: ResumenDia | null = null;

  comisionHoy: number = 0;
  comisionMes: number = 0;

  ngOnInit() {
    const session = this.authService.obtenerUsuarioLocal();
    if (session && session.id) {
      this.peluqueroId = session.id;
      this.cargarDatosPeluquero();
    }
  }

  cargarDatosPeluquero() {
    this.peluqueroService.obtenerPorId(this.peluqueroId).subscribe({
      next: (peluquero: PeluqueroResponse) => {
        this.nombrePeluquero = `${peluquero.nombre} ${peluquero.apellido}`;
        this.comisionPorcentaje = peluquero.pcomision || 0;
        this.cargarAtenciones();
      },
      error: (err) => console.error('Error cargando perfil', err)
    });
  }

  cargarAtenciones() {
    this.atencionService.obtenerPorPeluquero(this.peluqueroId).subscribe({
      next: (atenciones) => {
        this.procesarComisiones(atenciones);
        this.cdr.detectChanges();
      },
      error: (err) => console.error('Error cargando atenciones', err)
    });
  }

  procesarComisiones(atenciones: AtencionResponse[]) {
    const agrupado = new Map<string, ResumenDia>();
    const hoy = new Date().toISOString().split('T')[0];
    const mesActual = hoy.substring(0, 7);

    this.comisionHoy = 0;
    this.comisionMes = 0;

    atenciones.forEach(atencion => {
      if (atencion.estado !== 'PAGADA' && atencion.estado !== 'FINALIZADA') return;

      const fechaAtencion = atencion.fecha;
      const misDetalles = atencion.detalles?.filter(d => d.peluqueroId === this.peluqueroId) || [];
      const valorMisServicios = misDetalles.reduce((sum, d) => sum + (d.precio || 0), 0);

      if (valorMisServicios === 0) return;

      const comisionGanada = valorMisServicios * (this.comisionPorcentaje / 100);

      if (fechaAtencion === hoy) this.comisionHoy += comisionGanada;
      if (fechaAtencion.startsWith(mesActual)) this.comisionMes += comisionGanada;

      if (!agrupado.has(fechaAtencion)) {
        agrupado.set(fechaAtencion, {
          fecha: fechaAtencion,
          totalAtenciones: 0,
          totalComision: 0,
          atenciones: []
        });
      }

      const dia = agrupado.get(fechaAtencion)!;
      dia.totalAtenciones += 1;
      dia.totalComision += comisionGanada;
      dia.atenciones.push(atencion);
    });

    this.resumenDias = Array.from(agrupado.values()).sort((a, b) => b.fecha.localeCompare(a.fecha));
    
    if (this.resumenDias.length > 0 && !this.diaSeleccionado) {
      this.diaSeleccionado = this.resumenDias[0];
    }
  }

  seleccionarDia(dia: ResumenDia) {
    this.diaSeleccionado = dia;
  }

  calcularValorServicio(atencion: AtencionResponse): number {
    const misDetalles = atencion.detalles?.filter(d => d.peluqueroId === this.peluqueroId) || [];
    return misDetalles.reduce((sum, d) => sum + (d.precio || 0), 0);
  }

  // 🔥 NUEVO MÉTODO: Calcula la comisión de una atención específica de forma segura
  calcularComisionAtencion(atencion: AtencionResponse): number {
    const valor = this.calcularValorServicio(atencion);
    const porcentaje = this.comisionPorcentaje || 0;
    const comision = valor * (porcentaje / 100);
    return isNaN(comision) ? 0 : comision; // Evita errores si hay valores nulos
  }
}