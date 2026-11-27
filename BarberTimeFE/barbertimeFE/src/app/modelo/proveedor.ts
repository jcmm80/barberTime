export interface ProveedorRequest {
  nombre: string;
  nit_documento: string;
  contacto_nombre: string;
  estado: string;
  peluqueriaId: number;
}

export interface ProveedorResponse {
  id: number;
  nombre: string;
  nit_documento: string;
  contacto_nombre: string;
  estado: string;
  peluqueriaId: number;
}