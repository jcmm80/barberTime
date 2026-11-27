package com.BarberTime.BarberTime.dto;

import jakarta.validation.constraints.NotNull;
import java.time.DayOfWeek;
import java.time.LocalTime;

public class HorarioAtencionDTO {

    public record Request(
            @NotNull(message = "El día de la semana es obligatorio")
            DayOfWeek diaSemana,

            @NotNull(message = "La hora de apertura es obligatoria")
            LocalTime horaApertura,

            @NotNull(message = "La hora de cierre es obligatoria")
            LocalTime horaCierre,

            @NotNull(message = "Debe indicar si el bloque está activo")
            Boolean activo,

            @NotNull(message = "El ID de la peluquería es obligatorio")
            Long peluqueriaId
    ) {}

    public record Response(
            Long id,
            DayOfWeek diaSemana,
            LocalTime horaApertura,
            LocalTime horaCierre,
            Boolean activo,
            Long peluqueriaId
    ) {}
}