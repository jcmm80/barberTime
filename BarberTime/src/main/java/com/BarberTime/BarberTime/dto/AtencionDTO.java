package com.BarberTime.BarberTime.dto;

import com.BarberTime.BarberTime.entity.EstadoAtencion;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class AtencionDTO {

    public record Request(
            LocalDate fecha,
            LocalDate fechaReserva,
            LocalTime horaInicio,
            Long clienteId,
            Long peluqueriaId,
            List<DetalleAtencionDTO.Request> detalles
    ) {}

    public record Response(
            Long id,
            LocalDate fecha,
            LocalTime horaInicio,
            LocalTime horaFin,
            EstadoAtencion estado,
            Double descuento,
            Long clienteId,
            String clienteNombre,

            // 👇 DATOS DEL PELUQUERO AQUÍ 👇
            Long peluqueroId,
            String peluqueroNombre,
            // 👆 --------------------- 👆

            List<DetalleAtencionDTO.Response> detalles,
            Integer duracionReal,
            LocalDate fechaPago,
            LocalTime horaPago
    ) {}

    public record CancelarAtencionRequest(
            String motivo,
            Long usuarioId
    ) {}
}