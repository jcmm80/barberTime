package com.BarberTime.BarberTime.services;

import com.BarberTime.BarberTime.dto.PeluqueriaDTO;
import java.util.List;

public interface PeluqueriaService {
    PeluqueriaDTO.Response crear(PeluqueriaDTO.Request request);
    PeluqueriaDTO.Response obtenerPorId(Long id);
    List<PeluqueriaDTO.Response> obtenerTodas();
    PeluqueriaDTO.Response actualizar(Long id, PeluqueriaDTO.Request request);
    void eliminar(Long id);
}