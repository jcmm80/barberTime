package com.BarberTime.BarberTime.repository;

import com.BarberTime.BarberTime.entity.Atencion;
import com.BarberTime.BarberTime.entity.EstadoAtencion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface AtencionRepository extends JpaRepository<Atencion, Long> {

    // Historial de atenciones de un cliente
    List<Atencion> findByClienteId(Long clienteId);

    // Atenciones de un día específico
    List<Atencion> findByFecha(LocalDate fecha);

    // Atenciones por estado (Corregido a EstadoAtencion)
    List<Atencion> findByEstado(EstadoAtencion estado);

    @Query("SELECT DISTINCT a FROM Atencion a " +
            "JOIN a.detalles d " +
            "JOIN d.servicio s " +
            "WHERE s.peluqueria.id = :peluqueriaId AND a.fecha = :fecha")
    List<Atencion> findByPeluqueriaAndFecha(@Param("peluqueriaId") Long peluqueriaId, @Param("fecha") LocalDate fecha);

    @Query("SELECT DISTINCT a FROM Atencion a " +
            "JOIN a.detalles d " +
            "JOIN d.cubiculo c " +
            "WHERE c.peluqueria.id = :peluqueriaId AND a.fecha = :fecha")
    List<Atencion> findByPeluqueriaIdAndFecha(
            @Param("peluqueriaId") Long peluqueriaId,
            @Param("fecha") LocalDate fecha);

    List<Atencion> findByEstadoAndFecha(EstadoAtencion estado, LocalDate fecha);

    // 🔥 NUEVO: Buscar atenciones por Peluquero
    @Query("SELECT DISTINCT a FROM Atencion a " +
            "JOIN a.detalles d " +
            "WHERE d.peluquero.id = :peluqueroId " +
            "ORDER BY a.fecha DESC, a.horaInicio DESC")
    List<Atencion> findByPeluqueroId(@Param("peluqueroId") Long peluqueroId);
}