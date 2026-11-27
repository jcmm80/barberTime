export interface CategoriaRequest {
  descripcion: string;
  peluqueriaId: number;
}

export interface CategoriaResponse {
  id: number;
  descripcion: string;
  peluqueriaId: number;
  peluqueriaNombre: string;
}