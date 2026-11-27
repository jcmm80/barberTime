export interface ServicioRequest {
  nombre: string;
  descripcion: string;
  precio: number;
  duracion: number; // en minutos
  complejidad: number;
  requiereLavado: boolean;
  requiereProductos: boolean;
  porcentajeComision: number;
  peluqueriaId: number;
}

export interface ServicioResponse {
  id: number;
  nombre: string;
  descripcion: string;
  precio: number;
  duracion: number;
  requiereLavado: boolean;
  estado: string; // Ej: 'Activo', 'Inactivo'
  peluqueriaId: number;
}