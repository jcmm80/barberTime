package com.BarberTime.BarberTime.services.impl;

import com.BarberTime.BarberTime.dto.AgendaDTO;
import com.BarberTime.BarberTime.entity.Agenda;
import com.BarberTime.BarberTime.entity.Cubiculo;
import com.BarberTime.BarberTime.mappers.AgendaMapper;
import com.BarberTime.BarberTime.repository.AgendaRepository;
import com.BarberTime.BarberTime.repository.CubiculoRepository;
import com.BarberTime.BarberTime.services.AgendaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AgendaServiceImpl implements AgendaService {

    private final AgendaRepository agendaRepository;
    private final CubiculoRepository cubiculoRepository;
    private final AgendaMapper agendaMapper;

    @Override
    @Transactional
    public AgendaDTO.Response crear(AgendaDTO.Request request) {
        // 1. Validar que el cubículo exista
        Cubiculo cubiculo = cubiculoRepository.findById(request.cubiculoId())
                .orElseThrow(() -> new RuntimeException("Cubículo no encontrado con ID: " + request.cubiculoId()));

        // 2. Validación de lógica de horas
        if (request.horaInicio().isAfter(request.horaFin()) || request.horaInicio().equals(request.horaFin())) {
            throw new RuntimeException("La hora de inicio debe ser estrictamente menor a la hora de fin.");
        }

        // 3. (Opcional) Validar que no se cruce con otro bloqueo existente
        List<Agenda> bloqueosExistentes = agendaRepository.findByCubiculoIdAndFecha(request.cubiculoId(), request.fecha());
        for (Agenda b : bloqueosExistentes) {
            if (request.horaInicio().isBefore(b.getHoraFin()) && request.horaFin().isAfter(b.getHoraInicio())) {
                throw new RuntimeException("El horario seleccionado se cruza con un bloqueo existente (" + b.getMotivo() + ").");
            }
        }

        // 4. Guardar
        Agenda agenda = agendaMapper.toEntity(request, cubiculo);
        Agenda guardada = agendaRepository.save(agenda);

        return agendaMapper.toResponse(guardada);
    }

    @Override
    public List<AgendaDTO.Response> obtenerPorPeluqueriaYFecha(Long peluqueriaId, LocalDate fecha) {
        return agendaRepository.findByCubiculoPeluqueriaIdAndFecha(peluqueriaId, fecha)
                .stream()
                .map(agendaMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<AgendaDTO.Response> obtenerPorCubiculoYFecha(Long cubiculoId, LocalDate fecha) {
        return agendaRepository.findByCubiculoIdAndFecha(cubiculoId, fecha)
                .stream()
                .map(agendaMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public void eliminar(Long id) {
        if (!agendaRepository.existsById(id)) {
            throw new RuntimeException("Bloqueo de agenda no encontrado con ID: " + id);
        }
        agendaRepository.deleteById(id);
    }
}