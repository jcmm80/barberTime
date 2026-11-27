package com.BarberTime.BarberTime.mappers;

import com.BarberTime.BarberTime.dto.PrestamoDTO;
import com.BarberTime.BarberTime.entity.EstadoPrestamo;
import com.BarberTime.BarberTime.entity.Peluquero;
import com.BarberTime.BarberTime.entity.Prestamo;
import org.springframework.stereotype.Component;
import java.time.LocalDate;

@Component
public class PrestamoMapper {

    public Prestamo toEntity(PrestamoDTO.Request request, Peluquero empleado) {
        if (request == null) return null;

        Prestamo prestamo = new Prestamo();
        prestamo.setEmpleado(empleado);
        prestamo.setMetodoEntrega(request.metodoEntrega());
        prestamo.setConcepto(request.concepto());
        prestamo.setMontoTotal(request.montoTotal());
        prestamo.setMontoAbonado(0.0);
        prestamo.setEstado(EstadoPrestamo.SOLICITADO);
        prestamo.setNumeroCuotas(request.numeroCuotas());
        prestamo.setFechaPrestamo(LocalDate.now());

        // Calcular cuota sugerida
        if (request.numeroCuotas() != null && request.numeroCuotas() > 0) {
            prestamo.setValorCuotaSugerida(request.montoTotal() / request.numeroCuotas());
        } else {
            prestamo.setValorCuotaSugerida(request.montoTotal());
        }

        return prestamo;
    }

    public PrestamoDTO.Response toResponse(Prestamo prestamo) {
        if (prestamo == null) return null;

        Long empleadoId = prestamo.getEmpleado() != null ? prestamo.getEmpleado().getId() : null;
        String empleadoNombre = prestamo.getEmpleado() != null ?
                prestamo.getEmpleado().getNombre() + " " + prestamo.getEmpleado().getApellido() : null;

        return new PrestamoDTO.Response(
                prestamo.getId(),
                empleadoId,
                empleadoNombre,
                prestamo.getMetodoEntrega(),
                prestamo.getFechaPrestamo(),
                prestamo.getConcepto(),
                prestamo.getMontoTotal(),
                prestamo.getMontoAbonado(),
                prestamo.getEstado() != null ? prestamo.getEstado().name() : null,
                prestamo.getValorCuotaSugerida(),
                prestamo.getNumeroCuotas()
        );
    }
}