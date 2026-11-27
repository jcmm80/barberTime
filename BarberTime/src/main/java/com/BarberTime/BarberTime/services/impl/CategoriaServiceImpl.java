package com.BarberTime.BarberTime.services.impl;

import com.BarberTime.BarberTime.dto.CategoriaDTO;
import com.BarberTime.BarberTime.entity.Categoria;
import com.BarberTime.BarberTime.entity.Peluqueria;
import com.BarberTime.BarberTime.mappers.CategoriaMapper;
import com.BarberTime.BarberTime.repository.CategoriaRepository;
import com.BarberTime.BarberTime.repository.PeluqueriaRepository;
import com.BarberTime.BarberTime.services.CategoriaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoriaServiceImpl implements CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final PeluqueriaRepository peluqueriaRepository;
    private final CategoriaMapper categoriaMapper;

    @Override
    public CategoriaDTO.Response registrarCategoria(CategoriaDTO.Request request) {
        // 1. Validar que la peluquería exista
        Peluqueria peluqueria = peluqueriaRepository.findById(request.peluqueriaId())
                .orElseThrow(() -> new RuntimeException("Peluquería no encontrada con ID: " + request.peluqueriaId()));

        // 2. Mapear y asignar la relación
        Categoria categoria = categoriaMapper.toEntity(request);
        categoria.setPeluqueria(peluqueria);

        // 3. Guardar y retornar
        return categoriaMapper.toResponse(categoriaRepository.save(categoria));
    }

    @Override
    public CategoriaDTO.Response actualizarCategoria(Long id, CategoriaDTO.Request request) {
        // 1. Validar que la categoría exista
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada con ID: " + id));

        // 2. Actualizar los campos básicos
        categoria.setDescripcion(request.descripcion());

        // 3. Actualizar la relación con Peluquería si se envía
        if (request.peluqueriaId() != null) {
            Peluqueria peluqueria = peluqueriaRepository.findById(request.peluqueriaId())
                    .orElseThrow(() -> new RuntimeException("Peluquería no encontrada con ID: " + request.peluqueriaId()));
            categoria.setPeluqueria(peluqueria);
        }

        // 4. Guardar y retornar
        return categoriaMapper.toResponse(categoriaRepository.save(categoria));
    }

    @Override
    public List<CategoriaDTO.Response> listarCategorias() {
        return categoriaRepository.findAll().stream()
                .map(categoriaMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public CategoriaDTO.Response obtenerPorId(Long id) {
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada con ID: " + id));
        return categoriaMapper.toResponse(categoria);
    }

    @Override
    public void eliminarCategoria(Long id) {
        // Validamos primero que exista antes de borrar
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada con ID: " + id));
        categoriaRepository.delete(categoria);
    }

    public List<CategoriaDTO.Response> listarPorPeluqueria(Long peluqueriaId) {
        // 1. Buscamos en la base de datos usando el repositorio
        List<com.BarberTime.BarberTime.entity.Categoria> categoriasEntidad =
                categoriaRepository.findByPeluqueriaId(peluqueriaId);

        // 2. Convertimos la lista de Entidades a DTOs usando tu mapper
        return categoriasEntidad.stream()
                .map(categoriaMapper::toResponse) // Usa el método de tu clase CategoriaMapper
                .collect(Collectors.toList());
    }

}