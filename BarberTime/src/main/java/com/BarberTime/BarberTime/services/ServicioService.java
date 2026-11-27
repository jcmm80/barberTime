package com.BarberTime.BarberTime.services;

import com.BarberTime.BarberTime.dto.ServicioDTO;
import java.util.List;

public interface ServicioService {
    ServicioDTO.Response crear(ServicioDTO.Request request);
    ServicioDTO.Response obtenerPorId(Long id);
    List<ServicioDTO.Response> obtenerPorPeluqueria(Long peluqueriaId);
    ServicioDTO.Response actualizar(Long id, ServicioDTO.Request request);
    ServicioDTO.Response cambiarEstado(Long id, String nuevoEstado);
    void eliminar(Long id);
}