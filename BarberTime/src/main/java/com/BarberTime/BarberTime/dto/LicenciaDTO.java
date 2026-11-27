package com.BarberTime.BarberTime.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public class LicenciaDTO {

    public record Request(
            @NotBlank(message = "El código de licencia es obligatorio")
            String codigo,

            @NotNull(message = "La fecha de inicio es obligatoria")
            LocalDate fechaInicio,

            @NotNull(message = "La fecha de fin es obligatoria")
            LocalDate fechaFin,

            @NotBlank(message = "El estado es obligatorio")
            String estado,

            @NotNull(message = "Debe seleccionar una peluquería")
            Long peluqueriaId
    ) {}

    public record Response(
            Long id,
            String codigo,
            LocalDate fechaInicio,
            LocalDate fechaFin,
            String estado,
            Long peluqueriaId
    ) {}
}