export interface AdministradorRequest {
  login: string;
  password?: string;
  email: string;
  codigo: string;
  nombre: string;
  apellido: string;
  telefono: string;
  peluqueriaId: number;
}

export interface AdministradorResponse {
  id: number;
  codigo: string;
  nombre: string;
  apellido: string;
  peluqueriaId: number;
}