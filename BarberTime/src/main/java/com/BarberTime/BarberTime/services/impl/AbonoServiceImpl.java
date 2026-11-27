package com.BarberTime.BarberTime.services.impl;

import com.BarberTime.BarberTime.dto.AbonoDTO;
import com.BarberTime.BarberTime.entity.Abono;
import com.BarberTime.BarberTime.entity.EstadoPrestamo;
import com.BarberTime.BarberTime.entity.Prestamo;
import com.BarberTime.BarberTime.mappers.AbonoMapper;
import com.BarberTime.BarberTime.repository.AbonoRepository;
import com.BarberTime.BarberTime.repository.PrestamoRepository;
import com.BarberTime.BarberTime.services.AbonoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AbonoServiceImpl implements AbonoService {

    private final AbonoRepository abonoRepository;
    private final PrestamoRepository prestamoRepository;
    private final AbonoMapper abonoMapper;

    @Override
    @Transactional
    public AbonoDTO.Response registrarAbono(AbonoDTO.Request request) {
        Prestamo prestamo = prestamoRepository.findById(request.prestamoId())
                .orElseThrow(() -> new RuntimeException("Préstamo no encontrado"));

        // 🔥 Solo se puede abonar a préstamos ACTIVOS
        if (prestamo.getEstado() != EstadoPrestamo.ACTIVO) {
            throw new RuntimeException("Solo se pueden registrar abonos a préstamos en estado ACTIVO.");
        }

        if (request.montoAbono() <= 0) {
            throw new RuntimeException("El monto del abono debe ser mayor a cero.");
        }

        // 1. Calcular saldos
        Double saldoAnterior = prestamo.getMontoTotal() - prestamo.getMontoAbonado();

        // Prevenir que el abono sea mayor a la deuda
        if (request.montoAbono() > saldoAnterior) {
            throw new RuntimeException("El monto del abono (" + request.montoAbono() + ") supera la deuda actual (" + saldoAnterior + ")");
        }

        Double saldoNuevo = saldoAnterior - request.montoAbono();

        // 2. Crear el registro del Abono
        Abono abono = new Abono();
        abono.setPrestamo(prestamo);
        abono.setMontoAbono(request.montoAbono());
        abono.setSaldoAnterior(saldoAnterior);
        abono.setSaldoNuevo(saldoNuevo);
        abono.setFechaAbono(LocalDate.now());

        // 3. Actualizar el Prestamo
        prestamo.setMontoAbonado(prestamo.getMontoAbonado() + request.montoAbono());

        // 🔥 Usar <= 0 para evitar problemas de redondeo con Double
        if (saldoNuevo <= 0.01) {
            prestamo.setEstado(EstadoPrestamo.SALDADO);
            abono.setSaldoNuevo(0.0);
            prestamo.setMontoAbonado(prestamo.getMontoTotal());
        }

        prestamoRepository.save(prestamo);
        Abono guardado = abonoRepository.save(abono);

        return abonoMapper.toResponse(guardado);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AbonoDTO.Response> obtenerPorPrestamo(Long prestamoId) {
        return abonoRepository.findByPrestamoId(prestamoId)
                .stream()
                .map(abonoMapper::toResponse)
                .collect(Collectors.toList());
    }
}