package com.BarberTime.BarberTime.repository;

import com.BarberTime.BarberTime.entity.Prestamo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PrestamoRepository extends JpaRepository<Prestamo, Long> {
    // Obtener todos los préstamos de un peluquero específico
    List<Prestamo> findByEmpleadoId(Long empleadoId);
}