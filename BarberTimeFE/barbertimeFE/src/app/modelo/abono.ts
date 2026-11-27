export interface AbonoRequest {
  prestamoId: number;
  montoAbono: number;
}

export interface AbonoResponse {
  id: number;
  prestamoId: number;
  montoAbono: number;
  saldoAnterior: number;
  fechaAbono: string;
  saldoNuevo: number;
}