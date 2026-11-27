export interface CubiculoRequest {
  codigo: string;
  tipo: string;
  tieneEspejo: boolean;
  tieneLavacabezas: boolean;
  nombre: string;
  estado: string; // Ej: 'Disponible', 'Ocupado', 'Mantenimiento'
  peluqueriaId: number;
}

export interface CubiculoResponse {
  id: number;
  codigo: string;
  tipo: string;
  tieneEspejo: boolean;
  tieneLavacabezas: boolean;
  nombre: string;
  estado: string;
  peluqueriaId: number;
}