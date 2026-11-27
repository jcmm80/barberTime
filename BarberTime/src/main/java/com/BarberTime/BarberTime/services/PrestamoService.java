package com.BarberTime.BarberTime.services;

import com.BarberTime.BarberTime.dto.PrestamoDTO;
import java.util.List;

public interface PrestamoService {
    PrestamoDTO.Response crearPrestamo(PrestamoDTO.Request request);
    List<PrestamoDTO.Response> obtenerPorPeluquero(Long empleadoId);
    PrestamoDTO.Response obtenerPorId(Long id);
    PrestamoDTO.Response anularPrestamo(Long id);
    List<PrestamoDTO.Response> obtenerTodos();
    PrestamoDTO.Response aprobarPrestamo(Long id);
    PrestamoDTO.Response rechazarPrestamo(Long id);
}