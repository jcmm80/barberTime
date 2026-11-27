export interface Usuario {
  id: number;
  login: string;
  email: string;
  tipo: 'Super' | 'Administrador' | 'Cliente' | 'Peluquero';
  peluqueriaId?: number;
}

export interface LoginResponse {
  id: number;
  login: string;
  email: string;
  tipo: string;
}