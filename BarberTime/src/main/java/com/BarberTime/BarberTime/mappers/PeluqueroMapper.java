package com.BarberTime.BarberTime.mappers;

import com.BarberTime.BarberTime.dto.PeluqueroDTO;
import com.BarberTime.BarberTime.entity.Peluquero;
import com.BarberTime.BarberTime.entity.Peluqueria;
import org.springframework.stereotype.Component;

@Component
public class PeluqueroMapper {

    public Peluquero toEntity(PeluqueroDTO.Request request, Peluqueria peluqueria) {
        if (request == null) return null;

        Peluquero peluquero = new Peluquero();
        peluquero.setLogin(request.login());
        peluquero.setPassword(request.password());
        peluquero.setEmail(request.email());
        peluquero.setNombre(request.nombre());
        peluquero.setApellido(request.apellido());
        peluquero.setIdentificacion(request.identificacion());
        peluquero.setTelefono(request.telefono());
        peluquero.setEspecialidad(request.especialidad());
        peluquero.setFechaIngreso(request.fechaIngreso());
        peluquero.setPcomision(request.pcomision()); // <-- AGREGADO
        peluquero.setTipo("Peluquero");
        peluquero.setPeluqueria(peluqueria);
        return peluquero;
    }

    public PeluqueroDTO.Response toResponse(Peluquero peluquero) {
        if (peluquero == null) return null;

        Long peluqueriaId = (peluquero.getPeluqueria() != null) ? peluquero.getPeluqueria().getId() : null;
        String peluqueriaNombre = (peluquero.getPeluqueria() != null) ? peluquero.getPeluqueria().getNombre() : null;

        return new PeluqueroDTO.Response(
                peluquero.getId(),
                peluquero.getLogin(),
                peluquero.getNombre(),
                peluquero.getApellido(),
                peluquero.getEmail(),
                peluquero.getIdentificacion(),
                peluquero.getTelefono(),
                peluquero.getEspecialidad(),
                peluquero.getPuntajePromedio(),
                peluqueriaId,
                peluqueriaNombre,
                peluquero.getPcomision() // <-- AGREGADO
        );
    }
}