// En tu archivo modelo/peluquero.ts
export interface PeluqueroRequest {
  login: string;
  password: string;
  email: string;
  nombre: string;
  apellido: string;
  identificacion: string;
  telefono: string;
  especialidad: string;
  fechaIngreso: string;
  peluqueriaId: number;
  pcomision?: number; // <-- AGREGAR AQUÍ
}

export interface PeluqueroResponse {
  id: number;
  login: string;
  nombre: string;
  apellido: string;
  email: string;
  identificacion: string;
  telefono: string;
  especialidad: string;
  puntajePromedio: number;
  peluqueriaId: number;
  peluqueriaNombre: string;
  pcomision?: number; // <-- AGREGAR AQUÍ
}