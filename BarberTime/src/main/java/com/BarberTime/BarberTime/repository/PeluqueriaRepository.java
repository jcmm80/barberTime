package com.BarberTime.BarberTime.repository;

import com.BarberTime.BarberTime.entity.Peluqueria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PeluqueriaRepository extends JpaRepository<Peluqueria, Long> {

    // Buscar peluquerías por ciudad o barrio
    List<Peluqueria> findByCiudadContainingIgnoreCase(String ciudad);

    List<Peluqueria> findByBarrioContainingIgnoreCase(String barrio);

    // Filtrar por estado (ej. "ACTIVA", "INACTIVA")
    List<Peluqueria> findByEstado(String estado);
}