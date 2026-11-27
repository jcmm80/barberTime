package com.BarberTime.BarberTime.dto;

import java.time.LocalDate;

public class PrestamoDTO {

    public record Request(
            Long empleadoId,
            String metodoEntrega,
            String concepto,
            Double montoTotal,
            Integer numeroCuotas
    ) {}

    public record Response(
            Long id,
            Long empleadoId,
            String empleadoNombre,
            String metodoEntrega,
            LocalDate fechaPrestamo,
            String concepto,
            Double montoTotal,
            Double montoAbonado,
            String estado,
            Double valorCuotaSugerida,
            Integer numeroCuotas
    ) {}
}