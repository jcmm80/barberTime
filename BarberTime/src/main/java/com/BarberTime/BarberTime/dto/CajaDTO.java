package com.BarberTime.BarberTime.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public class CajaDTO {
    public record Request(
            Long peluqueriaId,
            Double base_inicial_efectivo,
            LocalDate fecha,
            String estado,
            LocalTime hora_apertura
    ) {}

    public record Response(
            Long id,
            Long peluqueriaId,
            Double base_inicial_efectivo,
            LocalDate fecha,
            String estado,
            Double total_ventas_productos,
            Double total_propinas_recaudadas,
            Integer total_atenciones,
            Double total_comisiones_generadas,
            LocalTime hora_apertura,
            LocalTime hora_cierre
    ) {}
}