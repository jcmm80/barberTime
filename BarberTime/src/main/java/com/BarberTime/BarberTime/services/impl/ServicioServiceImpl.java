package com.BarberTime.BarberTime.services.impl;

import com.BarberTime.BarberTime.dto.ServicioDTO;
import com.BarberTime.BarberTime.entity.Peluqueria;
import com.BarberTime.BarberTime.entity.Servicio;
import com.BarberTime.BarberTime.mappers.ServicioMapper;
import com.BarberTime.BarberTime.repository.PeluqueriaRepository;
import com.BarberTime.BarberTime.repository.ServicioRepository;
import com.BarberTime.BarberTime.services.ServicioService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ServicioServiceImpl implements ServicioService {

    private final ServicioRepository servicioRepository;
    private final PeluqueriaRepository peluqueriaRepository;
    private final ServicioMapper servicioMapper;

    @Override
    public ServicioDTO.Response crear(ServicioDTO.Request request) {
        Peluqueria peluqueria = peluqueriaRepository.findById(request.peluqueriaId())
                .orElseThrow(() -> new RuntimeException("Peluquería no encontrada con ID: " + request.peluqueriaId()));

        Servicio servicio = servicioMapper.toEntity(request, peluqueria);
        Servicio guardado = servicioRepository.save(servicio);

        return servicioMapper.toResponse(guardado);
    }

    @Override
    public ServicioDTO.Response obtenerPorId(Long id) {
        Servicio servicio = servicioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Servicio no encontrado con ID: " + id));
        return servicioMapper.toResponse(servicio);
    }

    @Override
    public List<ServicioDTO.Response> obtenerPorPeluqueria(Long peluqueriaId) {
        return servicioRepository.findByPeluqueriaId(peluqueriaId).stream()
                .map(servicioMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public ServicioDTO.Response actualizar(Long id, ServicioDTO.Request request) {
        Servicio servicio = servicioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Servicio no encontrado con ID: " + id));

        // Actualizamos los campos editables (no cambiamos la peluquería)
        servicio.setNombre(request.nombre());
        servicio.setDescripcion(request.descripcion());
        servicio.setPrecio(request.precio());
        servicio.setDuracion(request.duracion());
        servicio.setComplejidad(request.complejidad());
        servicio.setRequiereLavado(request.requiereLavado());
        servicio.setRequiereProductos(request.requiereProductos());
        servicio.setPorcentajeComision(request.porcentajeComision());

        return servicioMapper.toResponse(servicioRepository.save(servicio));
    }

    @Override
    public ServicioDTO.Response cambiarEstado(Long id, String nuevoEstado) {
        Servicio servicio = servicioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Servicio no encontrado con ID: " + id));

        servicio.setEstado(nuevoEstado);
        return servicioMapper.toResponse(servicioRepository.save(servicio));
    }

    @Override
    public void eliminar(Long id) {
        if (!servicioRepository.existsById(id)) {
            throw new RuntimeException("Servicio no encontrado con ID: " + id);
        }
        servicioRepository.deleteById(id);
    }
}