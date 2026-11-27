package com.BarberTime.BarberTime.mappers;

import com.BarberTime.BarberTime.dto.ServicioDTO;
import com.BarberTime.BarberTime.entity.Servicio;
import com.BarberTime.BarberTime.entity.Peluqueria;
import org.springframework.stereotype.Component;

@Component
public class ServicioMapper {

    public Servicio toEntity(ServicioDTO.Request request, Peluqueria peluqueria) {
        if (request == null) return null;

        Servicio servicio = new Servicio();
        servicio.setNombre(request.nombre());
        servicio.setDescripcion(request.descripcion());
        servicio.setPrecio(request.precio());
        servicio.setDuracion(request.duracion());
        servicio.setComplejidad(request.complejidad());
        servicio.setRequiereLavado(request.requiereLavado());
        servicio.setRequiereProductos(request.requiereProductos());
        servicio.setPorcentajeComision(request.porcentajeComision());
        servicio.setEstado("ACTIVO"); // Valor por defecto al crear
        servicio.setPeluqueria(peluqueria);

        return servicio;
    }

    public ServicioDTO.Response toResponse(Servicio servicio) {
        if (servicio == null) return null;

        Long peluqueriaId = (servicio.getPeluqueria() != null) ? servicio.getPeluqueria().getId() : null;

        return new ServicioDTO.Response(
                servicio.getId(),
                servicio.getNombre(),
                servicio.getDescripcion(),
                servicio.getPrecio(),
                servicio.getDuracion(),
                servicio.getRequiereLavado(),
                servicio.getEstado(),
                peluqueriaId
        );
    }
}