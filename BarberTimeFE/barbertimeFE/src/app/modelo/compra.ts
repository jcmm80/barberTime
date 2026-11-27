export interface DetalleCompraRequest {
  productoId: number;
  cantidad: number;
  precioCompra: number;
}

export interface CompraRequest {
  proveedorId: number;
  peluqueriaId: number;
  fecha_compra: string;
  estado_pago: string;
  detalles: DetalleCompraRequest[];
}

export interface DetalleItemCarrito {
  productoId: number;
  productoNombre: string;
  cantidad: number;
  precioCompra: number;
}