package com.BarberTime.BarberTime.mappers;

import com.BarberTime.BarberTime.dto.AtencionDTO;
import com.BarberTime.BarberTime.entity.Atencion;
import com.BarberTime.BarberTime.entity.DetalleAtencion; // 👈 Importación necesaria
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.stream.Collectors;

@Component
public class AtencionMapper {

    // Inyectamos el mapper de detalle para reutilizar la lógica
    @Autowired
    private DetalleAtencionMapper detalleAtencionMapper;

    public AtencionDTO.Response toResponse(Atencion atencion) {
        if (atencion == null) return null;

        // 🔥 EXTRAEMOS EL PELUQUERO DEL PRIMER DETALLE
        Long peluqueroId = null;
        String peluqueroNombre = null;

        if (atencion.getDetalles() != null && !atencion.getDetalles().isEmpty()) {
            DetalleAtencion primerDetalle = atencion.getDetalles().get(0);
            if (primerDetalle.getPeluquero() != null) {
                peluqueroId = primerDetalle.getPeluquero().getId();
                // Asegúrate de que tu entidad Peluquero tenga el método getNombre() o getNombreCompleto()
                peluqueroNombre = primerDetalle.getPeluquero().getNombre();
            }
        }

        return new AtencionDTO.Response(
                atencion.getId(),
                atencion.getFecha(),
                atencion.getHoraInicio(),
                atencion.getHoraFin(),
                atencion.getEstado(),
                atencion.getDescuento(),
                // Datos del cliente
                atencion.getCliente() != null ? atencion.getCliente().getId() : null,
                atencion.getCliente() != null ? atencion.getCliente().getNombre() : null,
                // Datos del peluquero (NUEVOS) 👇
                peluqueroId,
                peluqueroNombre,
                // Lista de detalles
                atencion.getDetalles() != null ? atencion.getDetalles().stream()
                        .map(detalleAtencionMapper::toResponse)
                        .collect(Collectors.toList())
                        : null,
                atencion.getDuracionReal(),
                atencion.getFechaPago(),
                atencion.getHoraPago()
        );
    }
}