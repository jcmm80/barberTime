package com.BarberTime.BarberTime.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public class ClienteDTO {

    public record Request(
            @NotBlank(message = "El nombre es obligatorio")
            String nombre,

            @NotBlank(message = "El apellido es obligatorio")
            String apellido,

            @NotBlank(message = "La identificación es obligatoria")
            String identificacion,

            @NotNull(message = "La fecha de nacimiento es obligatoria")

            String login,
            String password,
            String email,
            LocalDate fechaNacimiento,
            String direccion,
            String tipoCabello,
            String telefono,
            // Opcionales
            Double latitud,
            Double longitud
    ) {}

    public record Response(
            Long id,
            String login,
            String nombre,
            String apellido,
            String identificacion,
            LocalDate fechaNacimiento,
            String email,
            String telefono,
            String direccion,
            String tipoCabello,
            Double latitud,
            Double longitud
    ) {}
}