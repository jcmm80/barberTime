package com.BarberTime.BarberTime.mappers;

import com.BarberTime.BarberTime.dto.ProductoDTO;
import com.BarberTime.BarberTime.entity.Producto;
import org.springframework.stereotype.Component;

@Component
public class ProductoMapper {

    public ProductoDTO.Response toResponse(Producto producto) {
        if (producto == null) return null;

        Long catId = producto.getCategoria() != null ? producto.getCategoria().getId() : null;
        String catNombre = producto.getCategoria() != null ? producto.getCategoria().getDescripcion() : null;
        Long pelId = producto.getPeluqueria() != null ? producto.getPeluqueria().getId() : null;

        return new ProductoDTO.Response(
                producto.getId(),
                producto.getNombre(),
                producto.getStock(),
                catId,
                catNombre,
                pelId
        );
    }
}