package com.BarberTime.BarberTime.services.impl;

import com.BarberTime.BarberTime.dto.UsuarioDTO;
import com.BarberTime.BarberTime.entity.Cliente;
import com.BarberTime.BarberTime.entity.Usuario;
import com.BarberTime.BarberTime.mappers.UsuarioMapper;
import com.BarberTime.BarberTime.repository.ClienteRepository;
import com.BarberTime.BarberTime.repository.UsuarioRepository;
import com.BarberTime.BarberTime.services.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioMapper usuarioMapper;
    private final ClienteRepository clienteRepository;


    @Override
    public UsuarioDTO.Response login(String login, String password) {
        Usuario usuario = usuarioRepository.findByLogin(login)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // ⚠️ EN PRODUCCIÓN: Aquí deberías usar BCrypt para comparar el password encriptado
        if (!usuario.getPassword().equals(password)) {
            throw new RuntimeException("Contraseña incorrecta");
        }
        return usuarioMapper.toResponse(usuario);
    }

    @Override
    public UsuarioDTO.Response obtenerPorId(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con ID: " + id));
        return usuarioMapper.toResponse(usuario);
    }

    @Override
    public UsuarioDTO.Response loginRapido(String email) {
        // 1. Validar que sea un correo de Gmail
        if (email == null || !email.toLowerCase().endsWith("@gmail.com")) {
            throw new RuntimeException("El correo debe ser de dominio @gmail.com");
        }

        // 2. Buscar si ya existe
        Optional<Usuario> usuarioOpt = usuarioRepository.findByEmail(email);

        if (usuarioOpt.isPresent()) {
            // Si existe, simplemente devolvemos sus datos (Login directo)
            return usuarioMapper.toResponse(usuarioOpt.get());
        } else {
            // 3. Si no existe, lo creamos automáticamente como Cliente
            Cliente nuevoCliente = new Cliente();
            nuevoCliente.setEmail(email);
            nuevoCliente.setLogin(email.split("@")[0]); // Usamos la parte antes del @ como login
            nuevoCliente.setPassword("123456"); // Password temporal o aleatorio
            nuevoCliente.setTipo("Cliente");
            nuevoCliente.setNombre("Nuevo"); // Valores por defecto
            nuevoCliente.setApellido("Cliente");

            Cliente guardado = clienteRepository.save(nuevoCliente);
            return usuarioMapper.toResponse(guardado);
        }
    }

}