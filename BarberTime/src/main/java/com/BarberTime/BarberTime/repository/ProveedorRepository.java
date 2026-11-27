package com.BarberTime.BarberTime.repository;

import com.BarberTime.BarberTime.entity.Proveedor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProveedorRepository extends JpaRepository<Proveedor, Long> {

    // Búsqueda útil: Obtener todos los proveedores de una peluquería específica
    List<Proveedor> findByPeluqueriaId(Long peluqueriaId);

}