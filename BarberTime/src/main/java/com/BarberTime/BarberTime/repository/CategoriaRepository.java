package com.BarberTime.BarberTime.repository;

import com.BarberTime.BarberTime.entity.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
    List<Categoria> findByPeluqueriaId(Long peluqueriaId);
}