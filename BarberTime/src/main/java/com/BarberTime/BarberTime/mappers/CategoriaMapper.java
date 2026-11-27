package com.BarberTime.BarberTime.mappers;

import com.BarberTime.BarberTime.dto.CategoriaDTO;
import com.BarberTime.BarberTime.entity.Categoria;
import org.springframework.stereotype.Component;

@Component
public class CategoriaMapper {

    public CategoriaDTO.Response toResponse(Categoria categoria) {
        if (categoria == null) return null;

        // Validamos si la peluquería está asociada para evitar NullPointerException
        Long pelId = categoria.getPeluqueria() != null ? categoria.getPeluqueria().getId() : null;
        String pelNombre = categoria.getPeluqueria() != null ? categoria.getPeluqueria().getNombre() : null;

        return new CategoriaDTO.Response(
                categoria.getId(),
                categoria.getDescripcion(),
                pelId,
                pelNombre
        );
    }

    public Categoria toEntity(CategoriaDTO.Request request) {
        if (request == null) return null;

        return Categoria.builder()
                .descripcion(request.descripcion())
                // Nota: El objeto Peluqueria se asigna en el Service buscando el ID
                .build();
    }
}