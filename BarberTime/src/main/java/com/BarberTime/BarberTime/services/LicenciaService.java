package com.BarberTime.BarberTime.services;

import com.BarberTime.BarberTime.dto.LicenciaDTO;
import java.util.List;

public interface LicenciaService {
    LicenciaDTO.Response crear(LicenciaDTO.Request request);
    LicenciaDTO.Response obtenerPorId(Long id);
    List<LicenciaDTO.Response> obtenerPorPeluqueria(Long peluqueriaId);
    LicenciaDTO.Response actualizar(Long id, LicenciaDTO.Request request);
    void eliminar(Long id);
}