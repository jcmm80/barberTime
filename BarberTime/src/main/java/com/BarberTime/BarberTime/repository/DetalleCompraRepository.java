package com.BarberTime.BarberTime.repository;

import com.BarberTime.BarberTime.entity.DetalleCompra;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DetalleCompraRepository extends JpaRepository<DetalleCompra, Long> {

    // Búsqueda útil: Saber cuántas veces se ha comprado un producto específico
    List<DetalleCompra> findByProductoId(Long productoId);
}