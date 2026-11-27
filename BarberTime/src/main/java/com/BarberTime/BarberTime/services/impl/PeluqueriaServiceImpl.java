package com.BarberTime.BarberTime.services.impl;

import com.BarberTime.BarberTime.dto.PeluqueriaDTO;
import com.BarberTime.BarberTime.entity.Peluqueria;
import com.BarberTime.BarberTime.mappers.PeluqueriaMapper;
import com.BarberTime.BarberTime.repository.PeluqueriaRepository;
import com.BarberTime.BarberTime.services.PeluqueriaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PeluqueriaServiceImpl implements PeluqueriaService {

    private final PeluqueriaRepository peluqueriaRepository;
    private final PeluqueriaMapper peluqueriaMapper;

    @Override
    public PeluqueriaDTO.Response crear(PeluqueriaDTO.Request request) {
        Peluqueria peluqueria = peluqueriaMapper.toEntity(request);
        Peluqueria guardada = peluqueriaRepository.save(peluqueria);
        return peluqueriaMapper.toResponse(guardada);
    }

    @Override
    public PeluqueriaDTO.Response obtenerPorId(Long id) {
        Peluqueria peluqueria = peluqueriaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Peluquería no encontrada"));
        return peluqueriaMapper.toResponse(peluqueria);
    }

    @Override
    public List<PeluqueriaDTO.Response> obtenerTodas() {
        return peluqueriaRepository.findAll().stream()
                .map(peluqueriaMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public PeluqueriaDTO.Response actualizar(Long id, PeluqueriaDTO.Request request) {
        Peluqueria peluqueria = peluqueriaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Peluquería no encontrada"));

        // Actualizamos los campos manualmente o con un mapper de actualización
        peluqueria.setNombre(request.nombre());
        peluqueria.setTelefono(request.telefono());
        peluqueria.setCorreo(request.correo());
        // ... setear los demás campos ...

        return peluqueriaMapper.toResponse(peluqueriaRepository.save(peluqueria));
    }

    @Override
    public void eliminar(Long id) {
        if (!peluqueriaRepository.existsById(id)) {
            throw new RuntimeException("Peluquería no encontrada");
        }
        peluqueriaRepository.deleteById(id);
    }
}