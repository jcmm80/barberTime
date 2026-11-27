package com.BarberTime.BarberTime.mappers;

import com.BarberTime.BarberTime.dto.DetalleAtencionDTO;
import com.BarberTime.BarberTime.entity.Atencion;
import com.BarberTime.BarberTime.entity.Cubiculo;
import com.BarberTime.BarberTime.entity.DetalleAtencion;
import com.BarberTime.BarberTime.entity.Peluquero;
import com.BarberTime.BarberTime.entity.Servicio;
import org.springframework.stereotype.Component;

@Component
public class DetalleAtencionMapper {

    public DetalleAtencion toEntity(DetalleAtencionDTO.Request request,
                                    Atencion atencion,
                                    Servicio servicio,
                                    Peluquero peluquero,
                                    Cubiculo cubiculo) {
        if (request == null) return null;

        DetalleAtencion detalle = new DetalleAtencion();
        detalle.setHoraInicio(request.horaInicio());
        detalle.setEstado("PENDIENTE");
        detalle.setAtencion(atencion);
        detalle.setServicio(servicio);
        detalle.setPeluquero(peluquero);
        detalle.setCubiculo(cubiculo);

        return detalle;
    }

    public DetalleAtencionDTO.Response toResponse(DetalleAtencion detalle) {
        if (detalle == null) return null;

        // El orden de los datos aquí debe coincidir con el record Response
        return new DetalleAtencionDTO.Response(
                detalle.getId(),
                detalle.getServicio() != null ? detalle.getServicio().getId() : null,
                detalle.getServicio() != null ? detalle.getServicio().getNombre() : null,
                detalle.getServicio() != null ? detalle.getServicio().getPrecio() : 0.0, // Precio
                detalle.getPeluquero() != null ? detalle.getPeluquero().getId() : null,
                detalle.getPeluquero() != null ? detalle.getPeluquero().getNombre() : null,
                detalle.getCubiculo() != null ? detalle.getCubiculo().getId() : null,
                detalle.getCubiculo() != null ? detalle.getCubiculo().getNombre() : null,
                detalle.getHoraInicio(),
                detalle.getHoraFin(),
                detalle.getEstado()
        );
    }
}