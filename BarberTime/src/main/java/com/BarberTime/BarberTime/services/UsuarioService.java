package com.BarberTime.BarberTime.services;

import com.BarberTime.BarberTime.dto.UsuarioDTO;

public interface UsuarioService {
    UsuarioDTO.Response login(String login, String password);
    UsuarioDTO.Response obtenerPorId(Long id);
    UsuarioDTO.Response loginRapido(String email);
}