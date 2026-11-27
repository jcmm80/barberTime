package com.BarberTime.BarberTime.services.impl;

import com.BarberTime.BarberTime.dto.PrestamoDTO;
import com.BarberTime.BarberTime.entity.EstadoPrestamo;
import com.BarberTime.BarberTime.entity.Peluquero;
import com.BarberTime.BarberTime.entity.Prestamo;
import com.BarberTime.BarberTime.mappers.PrestamoMapper;
import com.BarberTime.BarberTime.repository.PeluqueroRepository;
import com.BarberTime.BarberTime.repository.PrestamoRepository;
import com.BarberTime.BarberTime.services.PrestamoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PrestamoServiceImpl implements PrestamoService {

    private final PrestamoRepository prestamoRepository;
    private final PeluqueroRepository peluqueroRepository;
    private final PrestamoMapper prestamoMapper;

    @Override
    @Transactional
    public PrestamoDTO.Response crearPrestamo(PrestamoDTO.Request request) {
        Peluquero empleado = peluqueroRepository.findById(request.empleadoId())
                .orElseThrow(() -> new RuntimeException("Peluquero no encontrado"));

        Prestamo prestamo = prestamoMapper.toEntity(request, empleado);
        Prestamo guardado = prestamoRepository.save(prestamo);
        return prestamoMapper.toResponse(guardado);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PrestamoDTO.Response> obtenerPorPeluquero(Long empleadoId) {
        return prestamoRepository.findByEmpleadoId(empleadoId)
                .stream()
                .map(prestamoMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public PrestamoDTO.Response obtenerPorId(Long id) {
        Prestamo prestamo = prestamoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Préstamo no encontrado"));
        return prestamoMapper.toResponse(prestamo);
    }

    @Override
    @Transactional
    public PrestamoDTO.Response anularPrestamo(Long id) {
        Prestamo prestamo = prestamoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Préstamo no encontrado con id: " + id));

        // 🔒 Solo se puede anular si está en estado SOLICITADO
        if (prestamo.getEstado() != EstadoPrestamo.SOLICITADO) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Solo se pueden anular préstamos en estado SOLICITADO. " +
                            "Estado actual: " + prestamo.getEstado());
        }

        prestamo.setEstado(EstadoPrestamo.ANULADO);
        Prestamo actualizado = prestamoRepository.save(prestamo);
        return prestamoMapper.toResponse(actualizado);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PrestamoDTO.Response> obtenerTodos() {
        return prestamoRepository.findAll()
                .stream()
                .map(prestamoMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public PrestamoDTO.Response aprobarPrestamo(Long id) {
        Prestamo prestamo = prestamoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Préstamo no encontrado con id: " + id));

        if (prestamo.getEstado() != EstadoPrestamo.SOLICITADO) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Solo se pueden aprobar préstamos en estado SOLICITADO. Estado actual: " + prestamo.getEstado());
        }

        prestamo.setEstado(EstadoPrestamo.ACTIVO);
        return prestamoMapper.toResponse(prestamoRepository.save(prestamo));
    }

    @Override
    @Transactional
    public PrestamoDTO.Response rechazarPrestamo(Long id) {
        Prestamo prestamo = prestamoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Préstamo no encontrado con id: " + id));

        if (prestamo.getEstado() != EstadoPrestamo.SOLICITADO) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Solo se pueden rechazar préstamos en estado SOLICITADO. Estado actual: " + prestamo.getEstado());
        }

        prestamo.setEstado(EstadoPrestamo.RECHAZADO);
        return prestamoMapper.toResponse(prestamoRepository.save(prestamo));
    }

}