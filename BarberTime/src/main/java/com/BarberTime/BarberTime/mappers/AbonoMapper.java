package com.BarberTime.BarberTime.mappers;

import com.BarberTime.BarberTime.dto.AbonoDTO;
import com.BarberTime.BarberTime.entity.Abono;
import com.BarberTime.BarberTime.entity.Prestamo;
import org.springframework.stereotype.Component;

@Component
public class AbonoMapper {

    public AbonoDTO.Response toResponse(Abono abono) {
        if (abono == null) return null;

        return new AbonoDTO.Response(
                abono.getId(),
                abono.getPrestamo() != null ? abono.getPrestamo().getId() : null,
                abono.getMontoAbono(),
                abono.getSaldoAnterior(),
                abono.getFechaAbono(),
                abono.getSaldoNuevo()
        );
    }
}