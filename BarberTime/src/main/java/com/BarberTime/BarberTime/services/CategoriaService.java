package com.BarberTime.BarberTime.services;

import com.BarberTime.BarberTime.dto.CategoriaDTO;
import java.util.List;

public interface CategoriaService {
    CategoriaDTO.Response registrarCategoria(CategoriaDTO.Request request);
    List<CategoriaDTO.Response> listarCategorias();
    CategoriaDTO.Response obtenerPorId(Long id);
    void eliminarCategoria(Long id);
    CategoriaDTO.Response actualizarCategoria(Long id, CategoriaDTO.Request request);
    List<CategoriaDTO.Response> listarPorPeluqueria(Long peluqueriaId);
}