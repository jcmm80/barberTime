package com.BarberTime.BarberTime.services.impl;

import com.BarberTime.BarberTime.dto.HorarioAtencionDTO;
import com.BarberTime.BarberTime.entity.HorarioAtencion;
import com.BarberTime.BarberTime.entity.Peluqueria;
import com.BarberTime.BarberTime.mappers.HorarioAtencionMapper;
import com.BarberTime.BarberTime.repository.HorarioAtencionRepository;
import com.BarberTime.BarberTime.repository.PeluqueriaRepository;
import com.BarberTime.BarberTime.services.HorarioAtencionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HorarioAtencionServiceImpl implements HorarioAtencionService {

    private final HorarioAtencionRepository horarioRepository;
    private final PeluqueriaRepository peluqueriaRepository;
    private final HorarioAtencionMapper horarioMapper;

    @Override
    @Transactional
    public HorarioAtencionDTO.Response guardar(HorarioAtencionDTO.Request request) {
        // 1. Validar que la peluquería exista
        Peluqueria peluqueria = peluqueriaRepository.findById(request.peluqueriaId())
                .orElseThrow(() -> new RuntimeException("Peluquería no encontrada con ID: " + request.peluqueriaId()));

        // 2. Validar lógica de horas (Apertura debe ser antes que Cierre)
        if (request.horaApertura().isAfter(request.horaCierre()) || request.horaApertura().equals(request.horaCierre())) {
            throw new RuntimeException("La hora de apertura debe ser estrictamente menor a la hora de cierre.");
        }

        // 3. (Opcional) Validar que no se cruce con otro turno del mismo día
        List<HorarioAtencion> turnosExistentes = horarioRepository
                .findByPeluqueriaIdAndDiaSemanaAndActivoTrue(request.peluqueriaId(), request.diaSemana());

        for (HorarioAtencion turno : turnosExistentes) {
            // Si el nuevo turno se cruza con uno existente
            if (request.horaApertura().isBefore(turno.getHoraCierre()) && request.horaCierre().isAfter(turno.getHoraApertura())) {
                throw new RuntimeException("El horario choca con otro turno existente para este día ("
                        + turno.getHoraApertura() + " - " + turno.getHoraCierre() + ").");
            }
        }

        // 4. Guardar
        HorarioAtencion horario = horarioMapper.toEntity(request, peluqueria);
        HorarioAtencion guardado = horarioRepository.save(horario);

        return horarioMapper.toResponse(guardado);
    }

    @Override
    public List<HorarioAtencionDTO.Response> obtenerPorPeluqueria(Long peluqueriaId) {
        return horarioRepository.findByPeluqueriaId(peluqueriaId).stream()
                .map(horarioMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<HorarioAtencionDTO.Response> obtenerPorPeluqueriaYDia(Long peluqueriaId, DayOfWeek diaSemana) {
        return horarioRepository.findByPeluqueriaIdAndDiaSemanaAndActivoTrue(peluqueriaId, diaSemana).stream()
                .map(horarioMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public void eliminar(Long id) {
        if (!horarioRepository.existsById(id)) {
            throw new RuntimeException("Horario no encontrado con ID: " + id);
        }
        horarioRepository.deleteById(id);
    }
}