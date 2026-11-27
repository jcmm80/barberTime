package com.BarberTime.BarberTime.mappers;

import com.BarberTime.BarberTime.dto.AdministradorDTO;
import com.BarberTime.BarberTime.entity.Administrador;
import com.BarberTime.BarberTime.entity.Peluqueria;
import org.springframework.stereotype.Component;

@Component
public class AdministradorMapper {

    public Administrador toEntity(AdministradorDTO.Request request, Peluqueria peluqueria) {
        if (request == null) return null;

        Administrador administrador = new Administrador();
        administrador.setLogin(request.login());
        administrador.setPassword(request.password()); // Recuerda encriptar esto en el Service
        administrador.setEmail(request.email());
        administrador.setCodigo(request.codigo());
        administrador.setNombre(request.nombre());
        administrador.setApellido(request.apellido());
        administrador.setTelefono(request.telefono());
        administrador.setTipo("Administrador");
        administrador.setPeluqueria(peluqueria); // Se pasa la entidad ya buscada en el servicio

        return administrador;
    }

    public AdministradorDTO.Response toResponse(Administrador administrador) {
        if (administrador == null) return null;

        Long peluqueriaId = (administrador.getPeluqueria() != null) ? administrador.getPeluqueria().getId() : null;

        return new AdministradorDTO.Response(
                administrador.getId(),
                administrador.getLogin(),
                administrador.getEmail(),
                administrador.getCodigo(),
                administrador.getNombre(),
                administrador.getApellido(),
                administrador.getTelefono(),
                administrador.getPeluqueria() != null ? administrador.getPeluqueria().getId() : null
        );
    }
}