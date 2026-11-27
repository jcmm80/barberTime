package com.BarberTime.BarberTime.repository;

import com.BarberTime.BarberTime.entity.Venta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VentaRepository extends JpaRepository<Venta, Long> {

    // Búsqueda útil: Historial de compras de un cliente
    List<Venta> findByClienteId(Long clienteId);

    // Búsqueda útil: Todas las ventas de la peluquería
    List<Venta> findByPeluqueriaId(Long peluqueriaId);

    @Query("SELECT v FROM Venta v WHERE v.numero_comprobante = :numero")
    Optional<Venta> findByNumeroComprobante(@Param("numero") String numeroComprobante);
}