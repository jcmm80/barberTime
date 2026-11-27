package com.BarberTime.BarberTime.services.impl;

import com.BarberTime.BarberTime.dto.LicenciaDTO;
import com.BarberTime.BarberTime.entity.Licencia;
import com.BarberTime.BarberTime.entity.Peluqueria;
import com.BarberTime.BarberTime.mappers.LicenciaMapper;
import com.BarberTime.BarberTime.repository.LicenciaRepository;
import com.BarberTime.BarberTime.repository.PeluqueriaRepository;
import com.BarberTime.BarberTime.services.LicenciaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional; // <-- Importante

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LicenciaServiceImpl implements LicenciaService {

    private final LicenciaRepository licenciaRepository;
    private final PeluqueriaRepository peluqueriaRepository;
    private final LicenciaMapper licenciaMapper;

    @Override
    @Transactional // <-- Añadido para asegurar la transacción
    public LicenciaDTO.Response crear(LicenciaDTO.Request request) {
        Peluqueria peluqueria = peluqueriaRepository.findById(request.peluqueriaId())
                .orElseThrow(() -> new RuntimeException("Peluquería no encontrada con ID: " + request.peluqueriaId()));

        // REGLA DE NEGOCIO: Si la nueva licencia es "Actual", desactivamos las anteriores
        if ("Actual".equalsIgnoreCase(request.estado())) {
            desactivarLicenciasAnteriores(request.peluqueriaId(), null);
        }

        Licencia licencia = licenciaMapper.toEntity(request, peluqueria);
        Licencia guardada = licenciaRepository.save(licencia);

        return licenciaMapper.toResponse(guardada);
    }

    @Override
    public LicenciaDTO.Response obtenerPorId(Long id) {
        Licencia licencia = licenciaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Licencia no encontrada con ID: " + id));
        return licenciaMapper.toResponse(licencia);
    }

    @Override
    public List<LicenciaDTO.Response> obtenerPorPeluqueria(Long peluqueriaId) {
        return licenciaRepository.findByPeluqueriaId(peluqueriaId).stream()
                .map(licenciaMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional // <-- Añadido para asegurar la transacción
    public LicenciaDTO.Response actualizar(Long id, LicenciaDTO.Request request) {
        Licencia licencia = licenciaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Licencia no encontrada con ID: " + id));

        // REGLA DE NEGOCIO: Si se está actualizando a "Actual", desactivamos las demás
        if ("Actual".equalsIgnoreCase(request.estado())) {
            // Pasamos el ID actual para que la función no modifique esta misma licencia
            desactivarLicenciasAnteriores(licencia.getPeluqueria().getId(), id);
        }

        licencia.setCodigo(request.codigo());
        licencia.setFechaInicio(request.fechaInicio());
        licencia.setFechaFin(request.fechaFin());
        licencia.setEstado(request.estado());

        return licenciaMapper.toResponse(licenciaRepository.save(licencia));
    }

    @Override
    public void eliminar(Long id) {
        if (!licenciaRepository.existsById(id)) {
            throw new RuntimeException("Licencia no encontrada con ID: " + id);
        }
        licenciaRepository.deleteById(id);
    }

    /**
     * Método auxiliar para recorrer las licencias de una peluquería y poner su estado en "Anterior".
     * @param peluqueriaId El ID de la peluquería.
     * @param licenciaExcluidaId El ID de la licencia que NO se debe modificar (la que se acaba de crear/actualizar).
     */
    private void desactivarLicenciasAnteriores(Long peluqueriaId, Long licenciaExcluidaId) {
        List<Licencia> licenciasExistentes = licenciaRepository.findByPeluqueriaId(peluqueriaId);

        for (Licencia l : licenciasExistentes) {
            // Si la licencia no es la que estamos excluyendo (o es una creación nueva donde excluida es null)
            if (licenciaExcluidaId == null || !l.getId().equals(licenciaExcluidaId)) {
                if ("Actual".equalsIgnoreCase(l.getEstado())) {
                    l.setEstado("Anterior");
                    licenciaRepository.save(l);
                }
            }
        }
    }
}