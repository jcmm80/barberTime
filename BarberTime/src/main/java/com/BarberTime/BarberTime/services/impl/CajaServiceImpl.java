package com.BarberTime.BarberTime.services.impl;

import com.BarberTime.BarberTime.dto.CajaDTO;
import com.BarberTime.BarberTime.entity.Caja;
import com.BarberTime.BarberTime.entity.Peluqueria;
import com.BarberTime.BarberTime.mappers.CajaMapper;
import com.BarberTime.BarberTime.repository.CajaRepository;
import com.BarberTime.BarberTime.repository.PeluqueriaRepository;
import com.BarberTime.BarberTime.services.CajaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CajaServiceImpl implements CajaService {

    private final CajaRepository cajaRepository;
    private final PeluqueriaRepository peluqueriaRepository;
    private final CajaMapper cajaMapper;

    @Override
    public CajaDTO.Response abrirCaja(CajaDTO.Request request) {
        Peluqueria peluqueria = peluqueriaRepository.findById(request.peluqueriaId())
                .orElseThrow(() -> new RuntimeException("Peluquería no encontrada"));

        Caja caja = cajaMapper.toEntity(request);
        caja.setPeluqueria(peluqueria);

        return cajaMapper.toResponse(cajaRepository.save(caja));
    }

    @Override
    public CajaDTO.Response cerrarCaja(Long id, CajaDTO.Request request) {
        Caja caja = cajaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Caja no encontrada"));

        caja.setEstado("CERRADA");
        // Aquí se asume que el frontend o el sistema pasa los totales calculados
        // En un caso real, estos se calcularían consultando las ventas asociadas a esta caja.

        return cajaMapper.toResponse(cajaRepository.save(caja));
    }

    @Override
    public List<CajaDTO.Response> listarCajas() {
        return cajaRepository.findAll().stream()
                .map(cajaMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public CajaDTO.Response obtenerPorId(Long id) {
        Caja caja = cajaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Caja no encontrada"));
        return cajaMapper.toResponse(caja);
    }
}