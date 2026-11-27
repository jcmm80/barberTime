package com.BarberTime.BarberTime.services.impl;

import com.BarberTime.BarberTime.dto.ClienteDTO;
import com.BarberTime.BarberTime.entity.Cliente;
import com.BarberTime.BarberTime.mappers.ClienteMapper;
import com.BarberTime.BarberTime.repository.ClienteRepository;
import com.BarberTime.BarberTime.services.ClienteService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ClienteServiceImpl implements ClienteService {

    private final ClienteRepository clienteRepository;
    private final ClienteMapper clienteMapper;

    @Override
    public ClienteDTO.Response crear(ClienteDTO.Request request) {
        // 1. Validación extra: Evitar correos duplicados
        // (Puedes agregar esta validación en UsuarioService o aquí si lo prefieres)

        // 2. Mapear y guardar
        Cliente cliente = clienteMapper.toEntity(request);
        Cliente guardado = clienteRepository.save(cliente);

        return clienteMapper.toResponse(guardado);
    }

    @Override
    public ClienteDTO.Response obtenerPorId(Long id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado con ID: " + id));
        return clienteMapper.toResponse(cliente);
    }

    @Override
    public List<ClienteDTO.Response> obtenerTodos() {
        return clienteRepository.findAll().stream()
                .map(clienteMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<ClienteDTO.Response> buscarPorApellido(String apellido) {
        return clienteRepository.findByApellidoContainingIgnoreCase(apellido).stream()
                .map(clienteMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public ClienteDTO.Response obtenerPorTelefono(String telefono) {
        Cliente cliente = clienteRepository.findByTelefono(telefono)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado con teléfono: " + telefono));
        return clienteMapper.toResponse(cliente);
    }

    @Override
    public ClienteDTO.Response actualizar(Long id, ClienteDTO.Request request) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado con ID: " + id));

        // Actualizamos los campos permitidos (evitamos cambiar el login/email si no es necesario)
        cliente.setNombre(request.nombre());
        cliente.setApellido(request.apellido());
        cliente.setDireccion(request.direccion());
        cliente.setLatitud(request.latitud());
        cliente.setLongitud(request.longitud());
        cliente.setTelefono(request.telefono());
        cliente.setFechaNacimiento(request.fechaNacimiento());
        cliente.setTipoCabello(request.tipoCabello());

        // Si el email cambió, también lo actualizamos
        if (request.email() != null && !request.email().isBlank()) {
            cliente.setEmail(request.email());
        }

        return clienteMapper.toResponse(clienteRepository.save(cliente));
    }

    @Override
    public void eliminar(Long id) {
        if (!clienteRepository.existsById(id)) {
            throw new RuntimeException("Cliente no encontrado con ID: " + id);
        }
        clienteRepository.deleteById(id);
    }
}