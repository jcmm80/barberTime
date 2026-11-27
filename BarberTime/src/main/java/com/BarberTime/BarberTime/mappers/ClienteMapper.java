package com.BarberTime.BarberTime.mappers;

import com.BarberTime.BarberTime.dto.ClienteDTO;
import com.BarberTime.BarberTime.entity.Cliente;
import org.springframework.stereotype.Component;

@Component
public class ClienteMapper {

    public Cliente toEntity(ClienteDTO.Request request) {
        if (request == null) return null;

        Cliente cliente = new Cliente();
        cliente.setLogin(request.login());
        cliente.setPassword(request.password()); // Ojo: Aquí deberías encriptar antes de guardar
        cliente.setEmail(request.email());
        cliente.setNombre(request.nombre());
        cliente.setApellido(request.apellido());
        cliente.setDireccion(request.direccion());
        cliente.setLatitud(request.latitud());
        cliente.setLongitud(request.longitud());
        cliente.setTelefono(request.telefono());
        cliente.setFechaNacimiento(request.fechaNacimiento());
        cliente.setTipoCabello(request.tipoCabello());
        cliente.setTipo("Cliente"); // Seteamos el tipo automáticamente
        return cliente;
    }

    public ClienteDTO.Response toResponse(Cliente cliente) {
        if (cliente == null) return null;

        return new ClienteDTO.Response(
                cliente.getId(),               // 1. Long
                cliente.getLogin(),            // 2. String
                cliente.getNombre(),           // 3. String
                cliente.getApellido(),         // 4. String
                cliente.getIdentificacion(),   // 5. String
                cliente.getFechaNacimiento(),  // 6. LocalDate  <-- ¡AQUÍ ESTABA EL PROBLEMA!
                cliente.getEmail(),            // 7. String
                cliente.getTelefono(),         // 8. String
                cliente.getDireccion(),        // 9. String
                cliente.getTipoCabello(),      // 10. String
                cliente.getLatitud(),          // 11. Double
                cliente.getLongitud()
        );
    }
}