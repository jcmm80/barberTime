package com.BarberTime.BarberTime.repository;

import com.BarberTime.BarberTime.entity.Licencia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.time.LocalDate;

@Repository
public interface LicenciaRepository extends JpaRepository<Licencia, Long> {

    // Obtener licencias de una peluquería
    List<Licencia> findByPeluqueriaId(Long peluqueriaId);

    // Obtener licencias vigentes en una fecha específica
    // (fechaInicio <= fecha AND fechaFin >= fecha)
    // List<Licencia> findByFechaInicioBeforeAndFechaFinAfter(LocalDate fecha, LocalDate fecha2);
}