package com.BarberTime.BarberTime.mappers;

import com.BarberTime.BarberTime.dto.AgendaDTO;
import com.BarberTime.BarberTime.entity.Agenda;
import com.BarberTime.BarberTime.entity.Cubiculo;
import org.springframework.stereotype.Component;

@Component
public class AgendaMapper {

    public Agenda toEntity(AgendaDTO.Request request, Cubiculo cubiculo) {
        Agenda agenda = new Agenda();
        agenda.setCubiculo(cubiculo);
        agenda.setFecha(request.fecha());
        agenda.setHoraInicio(request.horaInicio());
        agenda.setHoraFin(request.horaFin());
        agenda.setMotivo(request.motivo());
        return agenda;
    }

    public AgendaDTO.Response toResponse(Agenda agenda) {
        return new AgendaDTO.Response(
                agenda.getId(),
                agenda.getCubiculo().getId(),
                agenda.getCubiculo().getNombre(), // Traemos el nombre del cubículo
                agenda.getFecha(),
                agenda.getHoraInicio(),
                agenda.getHoraFin(),
                agenda.getMotivo()
        );
    }
}