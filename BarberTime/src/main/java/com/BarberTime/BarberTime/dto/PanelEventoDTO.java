package com.BarberTime.BarberTime.dto;

import java.time.LocalTime;

public class PanelEventoDTO {
    public record Response(
            Long cubiculoId,
            String nombreCubiculo,
            LocalTime horaInicio,      // Hora del bloque (ej. 15:00)
            LocalTime horaFin,         // Hora del bloque (ej. 16:00)
            String estado,
            String estadoAtencion,
            Long atencionId,
            String detalle,
            String servicioNombre,

            // 👇 AQUÍ ESTÁ EL CAMBIO DE ORDEN 👇
            Long peluqueroId,
            String peluqueroNombre,
            // 👆 --------------------------- 👆

            Integer minutosRestantes,
            Integer duracionReal,
            LocalTime horaInicioServicio,
            LocalTime horaFinServicio,
            LocalTime horaFinReal,
            LocalTime horaPago
    ) {}
}