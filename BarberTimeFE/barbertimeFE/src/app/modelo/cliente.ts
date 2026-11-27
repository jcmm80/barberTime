export interface ClienteRequest {
  login: string;       // <-- Agregado
  password?: string;   // <-- Agregado (opcional en tipado por si se edita después, pero obligatorio al crear)
  nombre: string;
  apellido: string;
  identificacion: string;
  fechaNacimiento: string;
  email?: string;
  telefono?: string;
  direccion?: string;
  tipoCabello?: string;
  latitud?: number;
  longitud?: number;
  
}

export interface ClienteResponse {
  id: number;
  login: string;
  nombre: string;
  apellido: string;
  identificacion: string;
  fechaNacimiento: string;
  email: string;
  telefono: string;
  direccion: string;
  tipoCabello: string;
  latitud: number;
  longitud: number;
}