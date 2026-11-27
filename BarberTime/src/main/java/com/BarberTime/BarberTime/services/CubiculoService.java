package com.BarberTime.BarberTime.services;

import com.BarberTime.BarberTime.dto.CubiculoDTO;
import java.util.List;

public interface CubiculoService {
    CubiculoDTO.Response crear(CubiculoDTO.Request request);
    CubiculoDTO.Response obtenerPorId(Long id);
    List<CubiculoDTO.Response> obtenerPorPeluqueria(Long peluqueriaId);
    List<CubiculoDTO.Response> obtenerDisponiblesPorPeluqueria(Long peluqueriaId);
    CubiculoDTO.Response actualizarEstado(Long id, String nuevoEstado);
    void eliminar(Long id);
}