package com.BarberTime.BarberTime.mappers;

import com.BarberTime.BarberTime.dto.CajaDTO;
import com.BarberTime.BarberTime.entity.Caja;
import org.springframework.stereotype.Component;

@Component
public class CajaMapper {

    public CajaDTO.Response toResponse(Caja caja) {
        if (caja == null) return null;

        return new CajaDTO.Response(
                caja.getId(),
                caja.getPeluqueria() != null ? caja.getPeluqueria().getId() : null,
                caja.getBase_inicial_efectivo(),
                caja.getFecha(),
                caja.getEstado(),
                caja.getTotal_ventas_productos(),
                caja.getTotal_propinas_recaudadas(),
                caja.getTotal_atenciones(),
                caja.getTotal_comisiones_generadas(),
                caja.getHora_apertura(),
                caja.getHora_cierre()
        );
    }

    public Caja toEntity(CajaDTO.Request request) {
        if (request == null) return null;

        return Caja.builder()
                .base_inicial_efectivo(request.base_inicial_efectivo())
                .fecha(request.fecha())
                .estado(request.estado())
                .hora_apertura(request.hora_apertura())
                // Nota: La peluquería se asigna en el Service
                .build();
    }
}