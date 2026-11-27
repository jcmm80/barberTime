export interface PeluqueriaRequest {
  nombre: string;
  latitud: number;
  longitud: number;
  fechaApertura: string; // Formato 'YYYY-MM-DD'
  razonSocial: string;
  telefono: string;
  correo: string;
  ciudad: string;
  barrio: string;
  horarioApertura: string; // Formato 'HH:mm:ss'
  horarioCierre: string;   // Formato 'HH:mm:ss'
  cantidadCubiculos: number;
}

export interface PeluqueriaResponse {
  id: number;
  nombre: string;
  razonSocial: string;
  telefono: string;
  correo: string;
  ciudad: string;
  barrio: string;
  puntajePromedio: number;
  estado: string;
  horarioApertura: string;
  horarioCierre: string;
}