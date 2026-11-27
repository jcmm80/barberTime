package com.BarberTime.BarberTime.services;

import com.BarberTime.BarberTime.dto.VentaDTO;
import java.util.List;

public interface VentaService {
    VentaDTO.Response registrarVenta(VentaDTO.Request request);
    List<VentaDTO.Response> listarVentas();
    VentaDTO.Response obtenerPorId(Long id);
    void anularVenta(Long id); // Método extra para devolver stock
}