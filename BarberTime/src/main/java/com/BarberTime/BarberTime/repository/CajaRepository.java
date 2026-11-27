package com.BarberTime.BarberTime.repository;

import com.BarberTime.BarberTime.entity.Caja;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface CajaRepository extends JpaRepository<Caja, Long> {

    // Búsqueda útil: Obtener las cajas de una peluquería
    List<Caja> findByPeluqueriaId(Long peluqueriaId);

    // Búsqueda útil: Encontrar la caja abierta de un día específico en una peluquería
    Optional<Caja> findByPeluqueriaIdAndFechaAndEstado(Long peluqueriaId, LocalDate fecha, String estado);
}