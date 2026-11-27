package com.BarberTime.BarberTime.repository;

import com.BarberTime.BarberTime.entity.HorarioAtencion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.DayOfWeek;
import java.util.List;

@Repository
public interface HorarioAtencionRepository extends JpaRepository<HorarioAtencion, Long> {

    // Trae todos los bloques de una peluquería (útil para la vista del administrador)
    List<HorarioAtencion> findByPeluqueriaId(Long peluqueriaId);

    // Trae los bloques de una peluquería para un día específico (útil para el calendario del cliente)
    List<HorarioAtencion> findByPeluqueriaIdAndDiaSemanaAndActivoTrue(Long peluqueriaId, DayOfWeek diaSemana);
}