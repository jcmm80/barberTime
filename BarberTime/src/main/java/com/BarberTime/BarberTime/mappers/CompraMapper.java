package com.BarberTime.BarberTime.mappers;

import com.BarberTime.BarberTime.dto.CompraDTO;
import com.BarberTime.BarberTime.entity.Compra;
import com.BarberTime.BarberTime.entity.DetalleCompra;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class CompraMapper {

    public CompraDTO.Response toResponse(Compra compra) {
        if (compra == null) return null;

        List<CompraDTO.DetalleCompraResponse> detallesResponse = compra.getDetalles() != null
                ? compra.getDetalles().stream().map(this::toDetalleResponse).collect(Collectors.toList())
                : Collections.emptyList();

        return new CompraDTO.Response(
                compra.getId(),
                compra.getProveedor() != null ? compra.getProveedor().getId() : null,
                compra.getProveedor() != null ? compra.getProveedor().getNombre() : null,
                compra.getPeluqueria() != null ? compra.getPeluqueria().getId() : null,
                compra.getFecha_compra(),
                compra.getEstado(),
                compra.getEstado_pago(),
                compra.getTotal_compra(),
                compra.getFecha_revision(),
                detallesResponse
        );
    }

    public CompraDTO.DetalleCompraResponse toDetalleResponse(DetalleCompra detalle) {
        if (detalle == null) return null;

        return new CompraDTO.DetalleCompraResponse(
                detalle.getId(),
                detalle.getProducto() != null ? detalle.getProducto().getId() : null,
                detalle.getProducto() != null ? detalle.getProducto().getNombre() : null,
                detalle.getCantidad(),
                detalle.getPrecio_compra() // <-- Agregado
        );
    }
}