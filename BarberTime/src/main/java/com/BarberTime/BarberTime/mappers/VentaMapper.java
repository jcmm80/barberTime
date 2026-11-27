package com.BarberTime.BarberTime.mappers;

import com.BarberTime.BarberTime.dto.VentaDTO;
import com.BarberTime.BarberTime.entity.Venta;
import com.BarberTime.BarberTime.entity.DetalleVenta;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class VentaMapper {

    public VentaDTO.Response toResponse(Venta venta) {
        if (venta == null) return null;

        List<VentaDTO.DetalleVentaResponse> detallesResponse = venta.getDetalles() != null
                ? venta.getDetalles().stream().map(this::toDetalleResponse).collect(Collectors.toList())
                : Collections.emptyList();

        // Atención es opcional (nullable)
        Long atencionId = venta.getAtencion() != null ? venta.getAtencion().getId() : null;

        // Asumo que tu entidad Cliente tiene un campo "nombre" o "nombreCompleto"
        String clienteNombre = venta.getCliente() != null ? venta.getCliente().getNombre() : null;

        return new VentaDTO.Response(
                venta.getId(),
                venta.getCliente() != null ? venta.getCliente().getId() : null,
                clienteNombre,
                atencionId,
                venta.getPeluqueria() != null ? venta.getPeluqueria().getId() : null,
                venta.getEstado(),
                venta.getPropina_total(),
                venta.getTotal_pagar(),
                venta.getFecha_cierre(),
                venta.getFecha_creacion(),
                venta.getFecha_revision(),
                venta.getNumero_comprobante(),
                detallesResponse
        );
    }

    public VentaDTO.DetalleVentaResponse toDetalleResponse(DetalleVenta detalle) {
        if (detalle == null) return null;

        return new VentaDTO.DetalleVentaResponse(
                detalle.getId(),
                detalle.getProducto() != null ? detalle.getProducto().getId() : null,
                detalle.getProducto() != null ? detalle.getProducto().getNombre() : null,
                detalle.getCantidad()
        );
    }
}