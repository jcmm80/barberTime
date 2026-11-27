package com.BarberTime.BarberTime.repository;

import com.BarberTime.BarberTime.entity.Compra;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CompraRepository extends JpaRepository<Compra, Long> {

    // Búsqueda útil: Obtener el historial de compras de un proveedor
    List<Compra> findByProveedorId(Long proveedorId);

    // Búsqueda útil: Obtener todas las compras realizadas en una peluquería
    List<Compra> findByPeluqueriaId(Long peluqueriaId);

    boolean existsByProveedorId(Long proveedorId);
}