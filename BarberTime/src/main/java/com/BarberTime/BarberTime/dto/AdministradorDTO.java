package com.BarberTime.BarberTime.dto;

public class AdministradorDTO {

    public record Request(
            String login,
            String password,
            String email,
            String codigo,
            String nombre,
            String apellido,
            String telefono,
            Long peluqueriaId
    ) {}

    public record Response(
            Long id,
            String login,
            String email,
            String codigo,
            String nombre,
            String apellido,
            String telefono,
            Long peluqueriaId
    ) {}
}