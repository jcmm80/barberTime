package com.BarberTime.BarberTime.dto;

import java.time.LocalDateTime;
import java.util.List;

public class CompraDTO {
    public record Request(
            Long proveedorId,
            Long peluqueriaId,
            LocalDateTime fecha_compra,
            String estado_pago,
            List<DetalleCompraRequest> detalles
    ) {}

    // Agregamos precioCompra
    public record DetalleCompraRequest(
            Long productoId,
            Integer cantidad,
            Double precioCompra
    ) {}

    public record Response(
            Long id,
            Long proveedorId,
            String proveedorNombre,
            Long peluqueriaId,
            LocalDateTime fecha_compra,
            String estado,
            String estado_pago,
            Double total_compra,
            LocalDateTime fecha_revision,
            List<DetalleCompraResponse> detalles
    ) {}

    // Agregamos precioCompra
    public record DetalleCompraResponse(
            Long id,
            Long productoId,
            String productoNombre,
            Integer cantidad,
            Double precioCompra
    ) {}
}