package com.BarberTime.BarberTime.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public class AgendaDTO {

    public record Request(
            Long cubiculoId,
            LocalDate fecha,
            LocalTime horaInicio,
            LocalTime horaFin,
            String motivo
    ) {}

    public record Response(
            Long id,
            Long cubiculoId,
            String nombreCubiculo, // Útil para mostrar en el frontend sin hacer otra consulta
            LocalDate fecha,
            LocalTime horaInicio,
            LocalTime horaFin,
            String motivo
    ) {}
}