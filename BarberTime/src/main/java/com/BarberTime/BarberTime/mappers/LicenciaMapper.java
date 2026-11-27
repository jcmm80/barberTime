package com.BarberTime.BarberTime.mappers;

import com.BarberTime.BarberTime.dto.LicenciaDTO;
import com.BarberTime.BarberTime.entity.Licencia;
import com.BarberTime.BarberTime.entity.Peluqueria;
import org.springframework.stereotype.Component;

@Component
public class LicenciaMapper {

    public Licencia toEntity(LicenciaDTO.Request request, Peluqueria peluqueria) {
        if (request == null) return null;

        Licencia licencia = new Licencia();
        licencia.setCodigo(request.codigo());
        licencia.setFechaInicio(request.fechaInicio());
        licencia.setFechaFin(request.fechaFin());
        licencia.setEstado(request.estado() != null ? request.estado() : "Actual"); // Valor por defecto
        licencia.setPeluqueria(peluqueria);

        return licencia;
    }

    public LicenciaDTO.Response toResponse(Licencia licencia) {
        if (licencia == null) return null;

        Long peluqueriaId = (licencia.getPeluqueria() != null) ? licencia.getPeluqueria().getId() : null;

        return new LicenciaDTO.Response(
                licencia.getId(),
                licencia.getCodigo(),
                licencia.getFechaInicio(),
                licencia.getFechaFin(),
                licencia.getEstado(),
                peluqueriaId
        );
    }
}