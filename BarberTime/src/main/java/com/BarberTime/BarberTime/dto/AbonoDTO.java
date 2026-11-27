package com.BarberTime.BarberTime.dto;

import java.time.LocalDate;

public class AbonoDTO {

    public record Request(
            Long prestamoId,
            Double montoAbono
    ) {}

    public record Response(
            Long id,
            Long prestamoId,
            Double montoAbono,
            Double saldoAnterior,
            LocalDate fechaAbono,
            Double saldoNuevo
    ) {}
}