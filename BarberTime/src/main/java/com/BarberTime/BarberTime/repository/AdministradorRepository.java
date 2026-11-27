package com.BarberTime.BarberTime.repository;

import com.BarberTime.BarberTime.entity.Administrador;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface AdministradorRepository extends JpaRepository<Administrador, Long> {

    // Obtener administradores por peluquería
    List<Administrador> findByPeluqueriaId(Long peluqueriaId);
}