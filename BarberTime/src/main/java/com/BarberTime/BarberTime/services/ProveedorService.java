package com.BarberTime.BarberTime.services;

import com.BarberTime.BarberTime.dto.ProveedorDTO;
import java.util.List;

public interface ProveedorService {
    ProveedorDTO.Response registrarProveedor(ProveedorDTO.Request request);
    ProveedorDTO.Response actualizarProveedor(Long id, ProveedorDTO.Request request);
    List<ProveedorDTO.Response> listarProveedores();
    ProveedorDTO.Response obtenerPorId(Long id);
    void eliminarProveedor(Long id);
    List<ProveedorDTO.Response> listarPorPeluqueria(Long peluqueriaId);
}