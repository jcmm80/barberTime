package com.BarberTime.BarberTime.services;

import com.BarberTime.BarberTime.dto.CompraDTO;
import java.util.List;

public interface CompraService {
    CompraDTO.Response registrarCompra(CompraDTO.Request request);
    List<CompraDTO.Response> listarCompras();
    CompraDTO.Response obtenerPorId(Long id);
}