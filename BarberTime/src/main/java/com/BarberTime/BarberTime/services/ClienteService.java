package com.BarberTime.BarberTime.services;

import com.BarberTime.BarberTime.dto.ClienteDTO;
import java.util.List;

public interface ClienteService {
    ClienteDTO.Response crear(ClienteDTO.Request request);
    ClienteDTO.Response obtenerPorId(Long id);
    List<ClienteDTO.Response> obtenerTodos();
    List<ClienteDTO.Response> buscarPorApellido(String apellido);
    ClienteDTO.Response obtenerPorTelefono(String telefono);
    ClienteDTO.Response actualizar(Long id, ClienteDTO.Request request);
    void eliminar(Long id);
}