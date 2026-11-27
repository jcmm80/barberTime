package com.BarberTime.BarberTime.repository;

import com.BarberTime.BarberTime.entity.DetalleVenta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DetalleVentaRepository extends JpaRepository<DetalleVenta, Long> {

    // Búsqueda útil: Saber en qué ventas se ha incluido un producto específico
    List<DetalleVenta> findByProductoId(Long productoId);
}