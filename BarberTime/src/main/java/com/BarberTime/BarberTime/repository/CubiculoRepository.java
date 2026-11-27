package com.BarberTime.BarberTime.repository;

import com.BarberTime.BarberTime.entity.Cubiculo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CubiculoRepository extends JpaRepository<Cubiculo, Long> {

    // Obtener los cubículos de una peluquería
    List<Cubiculo> findByPeluqueriaId(Long peluqueriaId);

    // Obtener solo los cubículos disponibles de una peluquería
    List<Cubiculo> findByPeluqueriaIdAndEstado(Long peluqueriaId, String estado);
}