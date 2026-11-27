package com.BarberTime.BarberTime.mappers;

import com.BarberTime.BarberTime.dto.UsuarioDTO;
import com.BarberTime.BarberTime.entity.Administrador;
import com.BarberTime.BarberTime.entity.Peluquero;
import com.BarberTime.BarberTime.entity.Usuario;
import org.springframework.stereotype.Component;

@Component
public class UsuarioMapper {

    public UsuarioDTO.Response toResponse(Usuario usuario) {
        if (usuario == null) return null;

        // 1. Por defecto, el ID de la peluquería es nulo (útil para Clientes o Super)
        Long peluqueriaId = null;

        // 2. Si el usuario es Administrador, extraemos su peluquería
        if (usuario instanceof Administrador) {
            Administrador admin = (Administrador) usuario;
            if (admin.getPeluqueria() != null) {
                peluqueriaId = admin.getPeluqueria().getId();
            }
        }
        // 3. Si el usuario es Peluquero, extraemos su peluquería
        else if (usuario instanceof Peluquero) {
            Peluquero peluquero = (Peluquero) usuario;
            if (peluquero.getPeluqueria() != null) {
                peluqueriaId = peluquero.getPeluqueria().getId();
            }
        }

        // 4. Retornamos el DTO con los 5 argumentos
        return new UsuarioDTO.Response(
                usuario.getId(),
                usuario.getLogin(),
                usuario.getEmail(),
                usuario.getTipo(),
                peluqueriaId // 👈 Pasamos el ID encontrado (o null)
        );
    }
}