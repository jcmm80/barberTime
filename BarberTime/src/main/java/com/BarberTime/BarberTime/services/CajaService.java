package com.BarberTime.BarberTime.services;

import com.BarberTime.BarberTime.dto.CajaDTO;
import java.util.List;

public interface CajaService {
    CajaDTO.Response abrirCaja(CajaDTO.Request request);
    CajaDTO.Response cerrarCaja(Long id, CajaDTO.Request request); // Reutilizamos el Request para enviar los totales finales
    List<CajaDTO.Response> listarCajas();
    CajaDTO.Response obtenerPorId(Long id);
}