export interface PrestamoRequest {
  empleadoId: number;
  metodoEntrega: string;
  concepto: string;
  montoTotal: number;
  numeroCuotas: number;
}

export interface PrestamoResponse {
  id: number;
  empleadoId: number;
  empleadoNombre: string;
  metodoEntrega: string;
  fechaPrestamo: string;
  concepto: string;
  montoTotal: number;
  montoAbonado: number;
  estado: string;
  valorCuotaSugerida: number;
  numeroCuotas: number;
}

// Interfaz para la tabla de proyección
export interface CuotaProyeccion {
  numero: number;
  valor: number;
  saldoRestante: number;
}