package com.BarberTime.BarberTime.services;

import com.BarberTime.BarberTime.dto.AdministradorDTO;
import java.util.List;

public interface AdministradorService {
    AdministradorDTO.Response crear(AdministradorDTO.Request request);
    AdministradorDTO.Response obtenerPorId(Long id);
    List<AdministradorDTO.Response> obtenerPorPeluqueria(Long peluqueriaId);
    void eliminar(Long id);
    AdministradorDTO.Response actualizar(Long id, AdministradorDTO.Request request);
}