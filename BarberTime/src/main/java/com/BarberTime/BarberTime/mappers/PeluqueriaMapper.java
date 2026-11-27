package com.BarberTime.BarberTime.mappers;

import com.BarberTime.BarberTime.dto.PeluqueriaDTO;
import com.BarberTime.BarberTime.entity.Peluqueria;
import org.springframework.stereotype.Component;

@Component
public class PeluqueriaMapper {

    public Peluqueria toEntity(PeluqueriaDTO.Request request) {
        if (request == null) return null;

        Peluqueria peluqueria = new Peluqueria();
        peluqueria.setNombre(request.nombre());
        peluqueria.setLatitud(request.latitud());
        peluqueria.setLongitud(request.longitud());
        peluqueria.setFechaApertura(request.fechaApertura());
        peluqueria.setRazonSocial(request.razonSocial());
        peluqueria.setTelefono(request.telefono());
        peluqueria.setCorreo(request.correo());
        peluqueria.setCiudad(request.ciudad());
        peluqueria.setBarrio(request.barrio());
        peluqueria.setHorarioApertura(request.horarioApertura());
        peluqueria.setHorarioCierre(request.horarioCierre());
        peluqueria.setCantidadCubiculos(request.cantidadCubiculos());
        peluqueria.setEstado("ACTIVA");
        peluqueria.setPuntajePromedio(0.0);
        return peluqueria;
    }

    public PeluqueriaDTO.Response toResponse(Peluqueria peluqueria) {
        if (peluqueria == null) return null;

        return new PeluqueriaDTO.Response(
                peluqueria.getId(),
                peluqueria.getNombre(),
                peluqueria.getRazonSocial(),
                peluqueria.getTelefono(),
                peluqueria.getCorreo(),
                peluqueria.getCiudad(),
                peluqueria.getBarrio(),
                peluqueria.getPuntajePromedio(),
                peluqueria.getEstado(),
                peluqueria.getHorarioApertura(),
                peluqueria.getHorarioCierre()
        );
    }
}