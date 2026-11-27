export interface AgendaRequest {
  cubiculoId: number;
  fecha: string; // Formato 'YYYY-MM-DD'
  horaInicio: string; // Formato 'HH:mm:ss' o 'HH:mm'
  horaFin: string;
  motivo: string;
}

export interface AgendaResponse {
  id: number;
  cubiculoId: number;
  nombreCubiculo: string;
  fecha: string;
  horaInicio: string;
  horaFin: string;
  motivo: string;
}