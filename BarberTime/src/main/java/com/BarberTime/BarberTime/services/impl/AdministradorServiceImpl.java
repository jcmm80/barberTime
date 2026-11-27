package com.BarberTime.BarberTime.services.impl;

import com.BarberTime.BarberTime.dto.AdministradorDTO;
import com.BarberTime.BarberTime.entity.Administrador;
import com.BarberTime.BarberTime.entity.Peluqueria;
import com.BarberTime.BarberTime.mappers.AdministradorMapper;
import com.BarberTime.BarberTime.repository.AdministradorRepository;
import com.BarberTime.BarberTime.repository.PeluqueriaRepository;
import com.BarberTime.BarberTime.services.AdministradorService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdministradorServiceImpl implements AdministradorService {

    private final AdministradorRepository administradorRepository;
    private final PeluqueriaRepository peluqueriaRepository;
    private final AdministradorMapper administradorMapper;

    @Override
    public AdministradorDTO.Response crear(AdministradorDTO.Request request) {
        // 1. Validar que la peluquería exista
        Peluqueria peluqueria = peluqueriaRepository.findById(request.peluqueriaId())
                .orElseThrow(() -> new RuntimeException("Peluquería no encontrada con ID: " + request.peluqueriaId()));

        // 2. Mapear a entidad y guardar
        Administrador administrador = administradorMapper.toEntity(request, peluqueria);
        Administrador guardado = administradorRepository.save(administrador);

        return administradorMapper.toResponse(guardado);
    }

    @Override
    public AdministradorDTO.Response obtenerPorId(Long id) {
        Administrador administrador = administradorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Administrador no encontrado con ID: " + id));
        return administradorMapper.toResponse(administrador);
    }

    @Override
    public List<AdministradorDTO.Response> obtenerPorPeluqueria(Long peluqueriaId) {
        return administradorRepository.findByPeluqueriaId(peluqueriaId).stream()
                .map(administradorMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public void eliminar(Long id) {
        if (!administradorRepository.existsById(id)) {
            throw new RuntimeException("Administrador no encontrado con ID: " + id);
        }
        administradorRepository.deleteById(id);
    }

    @Override
    public AdministradorDTO.Response actualizar(Long id, AdministradorDTO.Request request) {
        Administrador admin = administradorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Administrador no encontrado"));

        // Actualizamos los campos
        admin.setNombre(request.nombre());
        admin.setApellido(request.apellido());
        admin.setTelefono(request.telefono());
        admin.setEmail(request.email());
        admin.setLogin(request.login());
        admin.setCodigo(request.codigo());

        // Si envían una nueva contraseña, la actualizamos (recuerda encriptarla si usas Spring Security)
        if (request.password() != null && !request.password().isEmpty()) {
            // admin.setPassword(passwordEncoder.encode(request.password())); // Si usas BCrypt
            admin.setPassword(request.password()); // Solo si no usas encriptación
        }

        // Guardamos y mapeamos
        Administrador actualizado = administradorRepository.save(admin);

        // Retornamos el Response (Asegúrate de que incluya login, email, telefono)
        return new AdministradorDTO.Response(
                actualizado.getId(),
                actualizado.getLogin(),
                actualizado.getEmail(),
                actualizado.getCodigo(),
                actualizado.getNombre(),
                actualizado.getApellido(),
                actualizado.getTelefono(),
                actualizado.getPeluqueria() != null ? actualizado.getPeluqueria().getId() : null
        );
    }
}