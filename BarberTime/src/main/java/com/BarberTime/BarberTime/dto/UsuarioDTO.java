package com.BarberTime.BarberTime.dto;

public class UsuarioDTO {

    // Response
    public record Response(
            Long id,
            String login,
            String email,
            String tipo,
            Long peluqueriaId
    ) {}
}