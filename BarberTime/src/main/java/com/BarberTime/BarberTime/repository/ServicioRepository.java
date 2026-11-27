package com.BarberTime.BarberTime.repository;

import com.BarberTime.BarberTime.entity.Servicio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ServicioRepository extends JpaRepository<Servicio, Long> {

    // Obtener el catálogo de servicios de una peluquería
    List<Servicio> findByPeluqueriaId(Long peluqueriaId);

    // Buscar servicios por nombre
    List<Servicio> findByNombreContainingIgnoreCase(String nombre);
}