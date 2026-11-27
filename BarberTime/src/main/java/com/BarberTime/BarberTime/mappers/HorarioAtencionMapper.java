package com.BarberTime.BarberTime.mappers;

import com.BarberTime.BarberTime.dto.HorarioAtencionDTO;
import com.BarberTime.BarberTime.entity.HorarioAtencion;
import com.BarberTime.BarberTime.entity.Peluqueria;
import org.springframework.stereotype.Component;

@Component
public class HorarioAtencionMapper {

    public HorarioAtencion toEntity(HorarioAtencionDTO.Request request, Peluqueria peluqueria) {
        HorarioAtencion horario = new HorarioAtencion();
        horario.setDiaSemana(request.diaSemana());
        horario.setHoraApertura(request.horaApertura());
        horario.setHoraCierre(request.horaCierre());
        horario.setActivo(request.activo());
        horario.setPeluqueria(peluqueria);
        return horario;
    }

    public HorarioAtencionDTO.Response toResponse(HorarioAtencion horario) {
        return new HorarioAtencionDTO.Response(
                horario.getId(),
                horario.getDiaSemana(),
                horario.getHoraApertura(),
                horario.getHoraCierre(),
                horario.getActivo(),
                horario.getPeluqueria().getId()
        );
    }
}