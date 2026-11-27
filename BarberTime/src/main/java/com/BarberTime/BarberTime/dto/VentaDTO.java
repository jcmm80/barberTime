package com.BarberTime.BarberTime.dto;

import java.time.LocalDateTime;
import java.util.List;

public class VentaDTO {
    public record Request(
            Long clienteId,
            Long atencionId, // Puede ser null
            Long peluqueriaId,
            Long cajaId,
            Double propina_total,
            String numero_comprobante,
            List<DetalleVentaRequest> detalles
    ) {}

    public record DetalleVentaRequest(
            Long productoId,
            Integer cantidad
    ) {}

    public record Response(
            Long id,
            Long clienteId,
            String clienteNombre,
            Long atencionId,
            Long peluqueriaId,
            String estado,
            Double propina_total,
            Double total_pagar,
            LocalDateTime fecha_cierre,
            LocalDateTime fecha_creacion,
            LocalDateTime fecha_revision,
            String numero_comprobante,
            List<DetalleVentaResponse> detalles
    ) {}

    public record DetalleVentaResponse(
            Long id,
            Long productoId,
            String productoNombre,
            Integer cantidad
    ) {}
}