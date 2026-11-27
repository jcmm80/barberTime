package com.BarberTime.BarberTime.repository;

import com.BarberTime.BarberTime.entity.Peluquero;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface PeluqueroRepository extends JpaRepository<Peluquero, Long> {

    // Obtener todos los peluqueros que trabajan en una peluquería específica
    List<Peluquero> findByPeluqueriaId(Long peluqueriaId);

  //  Optional<Peluquero> findByUsuarioId(Long usuarioId);

    // Buscar peluqueros por especialidad (ej. "Barbería", "Color")
    List<Peluquero> findByEspecialidadContainingIgnoreCase(String especialidad);
}