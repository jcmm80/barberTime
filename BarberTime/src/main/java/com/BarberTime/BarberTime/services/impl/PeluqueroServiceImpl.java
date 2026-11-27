package com.BarberTime.BarberTime.services.impl;

import com.BarberTime.BarberTime.dto.PeluqueroDTO;
import com.BarberTime.BarberTime.entity.Peluqueria;
import com.BarberTime.BarberTime.entity.Peluquero;
import com.BarberTime.BarberTime.mappers.PeluqueroMapper;
import com.BarberTime.BarberTime.repository.PeluqueriaRepository;
import com.BarberTime.BarberTime.repository.PeluqueroRepository;
import com.BarberTime.BarberTime.services.PeluqueroService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PeluqueroServiceImpl implements PeluqueroService {

    private final PeluqueroRepository peluqueroRepository;
    private final PeluqueriaRepository peluqueriaRepository;
    private final PeluqueroMapper peluqueroMapper;

    @Override
    @Transactional
    public PeluqueroDTO.Response crear(PeluqueroDTO.Request request) {
        // 1. Buscar la peluquería a la que pertenece
        Peluqueria peluqueria = peluqueriaRepository.findById(request.peluqueriaId())
                .orElseThrow(() -> new RuntimeException("Peluquería no encontrada con ID: " + request.peluqueriaId()));

        // 2. Convertir DTO a Entidad
        Peluquero peluquero = peluqueroMapper.toEntity(request, peluqueria);

        // 3. Guardar en BD
        Peluquero peluqueroGuardado = peluqueroRepository.save(peluquero);

        // 4. Retornar respuesta
        return peluqueroMapper.toResponse(peluqueroGuardado);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PeluqueroDTO.Response> obtenerPorPeluqueria(Long peluqueriaId) {
        List<Peluquero> peluqueros = peluqueroRepository.findByPeluqueriaId(peluqueriaId);

        return peluqueros.stream()
                .map(peluqueroMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public PeluqueroDTO.Response obtenerPorId(Long id) {
        Peluquero peluquero = peluqueroRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Peluquero no encontrado con ID: " + id));

        return peluqueroMapper.toResponse(peluquero);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        if (!peluqueroRepository.existsById(id)) {
            throw new RuntimeException("No se puede eliminar. Peluquero no encontrado con ID: " + id);
        }
        peluqueroRepository.deleteById(id);
    }

    @Override
    @Transactional
    public PeluqueroDTO.Response actualizar(Long id, PeluqueroDTO.Request request) {
        Peluquero peluquero = peluqueroRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Peluquero no encontrado con ID: " + id));

        // Si la contraseña viene vacía, mantenemos la anterior
        if (request.password() != null && !request.password().isEmpty()) {
            peluquero.setPassword(request.password());
        }

        // Actualizamos los campos
        peluquero.setLogin(request.login()); // <-- AGREGADO
        peluquero.setEmail(request.email());
        peluquero.setNombre(request.nombre());
        peluquero.setApellido(request.apellido());
        peluquero.setIdentificacion(request.identificacion());
        peluquero.setTelefono(request.telefono());
        peluquero.setEspecialidad(request.especialidad());
        peluquero.setPcomision(request.pcomision()); // <-- AGREGADO (ESTE ERA EL PROBLEMA)

        Peluquero actualizado = peluqueroRepository.save(peluquero);
        return peluqueroMapper.toResponse(actualizado);
    }

}