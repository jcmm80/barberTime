export type EstadoCuota = 'PAGADA' | 'ABONO_PARCIAL' | 'PENDIENTE';

export interface CuotaPlan {
  numero: number;
  valor: number;
  pagado: number;
  pendiente: number;
  pagada: boolean;
  abonoParcial: boolean;
  esSiguiente: boolean;
  estado: EstadoCuota;
}

export interface PrestamoParaPlan {
  montoTotal: number;
  numeroCuotas: number;
  montoAbonado?: number | null;
}

/**
 * Construye el plan de pagos de un préstamo.
 * - La última cuota absorbe el redondeo del total.
 * - El monto abonado se distribuye en orden (cuota 1, 2, ...).
 * - Soporta abono parcial en la cuota actual.
 */
export function calcularPlanPagos(prestamo: PrestamoParaPlan): CuotaPlan[] {
  const n = Math.max(1, prestamo.numeroCuotas || 1);
  const total = prestamo.montoTotal || 0;
  const abonado = Math.max(0, prestamo.montoAbonado || 0);

  const base = Math.floor(total / n);
  const cuotas: CuotaPlan[] = [];
  let acumulado = 0;

  for (let i = 1; i <= n; i++) {
    const valor = i === n ? total - base * (n - 1) : base;
    const inicio = acumulado;
    const fin = inicio + valor;
    acumulado = fin;

    const pagado = Math.max(0, Math.min(valor, abonado - inicio));
    const pendiente = Math.max(0, valor - pagado);
    const pagada = pendiente <= 0;
    const abonoParcial = pagado > 0 && !pagada;

    cuotas.push({
      numero: i,
      valor,
      pagado,
      pendiente,
      pagada,
      abonoParcial,
      esSiguiente: false,
      estado: pagada ? 'PAGADA' : abonoParcial ? 'ABONO_PARCIAL' : 'PENDIENTE',
    });
  }

  // Marcar la primera cuota pendiente como "siguiente"
  const siguiente = cuotas.find(c => !c.pagada);
  if (siguiente) siguiente.esSiguiente = true;

  return cuotas;
}