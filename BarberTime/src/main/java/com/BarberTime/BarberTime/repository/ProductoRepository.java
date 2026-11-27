package com.BarberTime.BarberTime.repository;

import com.BarberTime.BarberTime.entity.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {
    List<Producto> findByCategoriaId(Long categoriaId);
    List<Producto> findByPeluqueriaId(Long peluqueriaId);
}