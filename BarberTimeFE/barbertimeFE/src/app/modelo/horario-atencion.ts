export interface HorarioAtencionRequest {
  diaSemana: string; // 'MONDAY', 'TUESDAY', etc.
  horaApertura: string; // '08:00:00'
  horaCierre: string; // '12:00:00'
  activo: boolean;
  peluqueriaId: number;
}

export interface HorarioAtencionResponse {
  id: number;
  diaSemana: string;
  horaApertura: string;
  horaCierre: string;
  activo: boolean;
  peluqueriaId: number;
}