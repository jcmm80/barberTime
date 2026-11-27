package com.BarberTime.BarberTime.repository;

import com.BarberTime.BarberTime.entity.DetalleAtencion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface DetalleAtencionRepository extends JpaRepository<DetalleAtencion, Long> {

    // Obtener los detalles de una atención específica
    List<DetalleAtencion> findByAtencionId(Long atencionId);

    // Obtener las atenciones asignadas a un peluquero específico
    List<DetalleAtencion> findByPeluqueroId(Long peluqueroId);

    // Obtener las atenciones que se realizaron en un cubículo específico
    List<DetalleAtencion> findByCubiculoId(Long cubiculoId);
}