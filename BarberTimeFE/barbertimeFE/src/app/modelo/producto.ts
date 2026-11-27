export interface ProductoRequest {
  nombre: string;
  stock: number;
  categoriaId: number;
  peluqueriaId: number;
}

export interface ProductoResponse {
  id: number;
  nombre: string;
  stock: number;
  categoriaId: number;
  categoriaNombre: string;
  peluqueriaId: number;
}