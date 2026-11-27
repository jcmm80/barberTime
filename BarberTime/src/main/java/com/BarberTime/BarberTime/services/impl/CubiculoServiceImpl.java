package com.BarberTime.BarberTime.services.impl;

import com.BarberTime.BarberTime.dto.CubiculoDTO;
import com.BarberTime.BarberTime.entity.Cubiculo;
import com.BarberTime.BarberTime.entity.Peluqueria;
import com.BarberTime.BarberTime.mappers.CubiculoMapper;
import com.BarberTime.BarberTime.repository.CubiculoRepository;
import com.BarberTime.BarberTime.repository.PeluqueriaRepository;
import com.BarberTime.BarberTime.services.CubiculoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CubiculoServiceImpl implements CubiculoService {

    private final CubiculoRepository cubiculoRepository;
    private final PeluqueriaRepository peluqueriaRepository;
    private final CubiculoMapper cubiculoMapper;

    @Override
    public CubiculoDTO.Response crear(CubiculoDTO.Request request) {
        Peluqueria peluqueria = peluqueriaRepository.findById(request.peluqueriaId())
                .orElseThrow(() -> new RuntimeException("Peluquería no encontrada con ID: " + request.peluqueriaId()));

        Cubiculo cubiculo = cubiculoMapper.toEntity(request, peluqueria);
        Cubiculo guardado = cubiculoRepository.save(cubiculo);

        return cubiculoMapper.toResponse(guardado);
    }

    @Override
    public CubiculoDTO.Response obtenerPorId(Long id) {
        Cubiculo cubiculo = cubiculoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cubículo no encontrado con ID: " + id));
        return cubiculoMapper.toResponse(cubiculo);
    }

    @Override
    public List<CubiculoDTO.Response> obtenerPorPeluqueria(Long peluqueriaId) {
        return cubiculoRepository.findByPeluqueriaId(peluqueriaId).stream()
                .map(cubiculoMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<CubiculoDTO.Response> obtenerDisponiblesPorPeluqueria(Long peluqueriaId) {
        // Asumiendo que el estado para disponible es "DISPONIBLE"
        return cubiculoRepository.findByPeluqueriaIdAndEstado(peluqueriaId, "DISPONIBLE").stream()
                .map(cubiculoMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public CubiculoDTO.Response actualizarEstado(Long id, String nuevoEstado) {
        Cubiculo cubiculo = cubiculoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cubículo no encontrado con ID: " + id));

        cubiculo.setEstado(nuevoEstado);
        return cubiculoMapper.toResponse(cubiculoRepository.save(cubiculo));
    }

    @Override
    public void eliminar(Long id) {
        if (!cubiculoRepository.existsById(id)) {
            throw new RuntimeException("Cubículo no encontrado con ID: " + id);
        }
        cubiculoRepository.deleteById(id);
    }
}