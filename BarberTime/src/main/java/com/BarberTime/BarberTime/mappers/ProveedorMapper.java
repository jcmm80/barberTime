package com.BarberTime.BarberTime.mappers;

import com.BarberTime.BarberTime.dto.ProveedorDTO;
import com.BarberTime.BarberTime.entity.Proveedor;
import org.springframework.stereotype.Component;

@Component
public class ProveedorMapper {

    public ProveedorDTO.Response toResponse(Proveedor proveedor) {
        if (proveedor == null) return null;

        return new ProveedorDTO.Response(
                proveedor.getId(),
                proveedor.getNombre(),
                proveedor.getNit_documento(),
                proveedor.getContacto_nombre(),
                proveedor.getEstado(),
                proveedor.getPeluqueria() != null ? proveedor.getPeluqueria().getId() : null
        );
    }

    public Proveedor toEntity(ProveedorDTO.Request request) {
        if (request == null) return null;

        return Proveedor.builder()
                .nombre(request.nombre())
                .nit_documento(request.nit_documento())
                .contacto_nombre(request.contacto_nombre())
                .estado(request.estado())
                // Nota: La peluquería se asigna en el Service buscando por ID
                .build();
    }
}