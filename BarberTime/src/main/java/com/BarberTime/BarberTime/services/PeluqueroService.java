package com.BarberTime.BarberTime.services;

import com.BarberTime.BarberTime.dto.PeluqueroDTO;

import java.util.List;

public interface PeluqueroService {

    PeluqueroDTO.Response crear(PeluqueroDTO.Request request);

    List<PeluqueroDTO.Response> obtenerPorPeluqueria(Long peluqueriaId);

    // Nuevos métodos requeridos por el controlador y el frontend
    PeluqueroDTO.Response obtenerPorId(Long id);

    void eliminar(Long id);

     PeluqueroDTO.Response actualizar(Long id, PeluqueroDTO.Request request);
}