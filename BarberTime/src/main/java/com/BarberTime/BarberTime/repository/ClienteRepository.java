package com.BarberTime.BarberTime.repository;

import com.BarberTime.BarberTime.entity.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    // Buscar clientes por apellido (útil para el buscador del administrador)
    List<Cliente> findByApellidoContainingIgnoreCase(String apellido);

    // Buscar por número de teléfono
    Optional<Cliente> findByTelefono(String telefono);
}