package com.BarberTime.BarberTime.dto;

import java.time.LocalTime;

public class DetalleAtencionDTO {

    public record Request(
            Long servicioId,
            Long peluqueroId,
            Long cubiculoId, // <-- Obligatorio para saber dónde se hace
            LocalTime horaInicio, // <-- Hora exacta de este detalle
            LocalTime horaFin
    ) {}

    public record Response(
            Long id,
            Long servicioId,
            String servicioNombre,
            Double precio,
            Long peluqueroId,
            String peluqueroNombre,
            Long cubiculoId,
            String cubiculoNombre,
            LocalTime horaInicio,
            LocalTime horaFin,
            String estado
    ) {}
}