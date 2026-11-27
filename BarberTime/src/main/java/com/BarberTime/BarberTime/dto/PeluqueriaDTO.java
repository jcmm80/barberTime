package com.BarberTime.BarberTime.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;

public class PeluqueriaDTO {

    public record Request(
            @NotBlank(message = "El nombre es obligatorio")
            @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
            String nombre,

            @NotNull(message = "La latitud es obligatoria")
            Double latitud,

            @NotNull(message = "La longitud es obligatoria")
            Double longitud,

            @NotNull(message = "La fecha de apertura es obligatoria")
            LocalDate fechaApertura,

            @NotBlank(message = "La razón social es obligatoria")
            @Size(max = 150, message = "La razón social no puede superar los 150 caracteres")
            String razonSocial,

            @NotBlank(message = "El teléfono es obligatorio")
            @Size(max = 20, message = "El teléfono no puede superar los 20 caracteres")
            String telefono,

            @NotBlank(message = "El correo es obligatorio")
            @Email(message = "El formato del correo no es válido")
            @Size(max = 100, message = "El correo no puede superar los 100 caracteres")
            String correo,

            @NotBlank(message = "La ciudad es obligatoria")
            String ciudad,

            @NotBlank(message = "El barrio es obligatorio")
            String barrio,

            @NotNull(message = "El horario de apertura es obligatorio")
            LocalTime horarioApertura,

            @NotNull(message = "El horario de cierre es obligatorio")
            LocalTime horarioCierre,

            @NotNull(message = "La cantidad de cubículos es obligatoria")
            @Min(value = 1, message = "Debe haber al menos 1 cubículo")
            Integer cantidadCubiculos
    ) {}

    public record Response(
            Long id,
            String nombre,
            String razonSocial,
            String telefono,
            String correo,
            String ciudad,
            String barrio,
            Double puntajePromedio,
            String estado,
            LocalTime horarioApertura,
            LocalTime horarioCierre
    ) {}
}