package com.BarberTime.BarberTime.repository;

import com.BarberTime.BarberTime.entity.Agenda;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface AgendaRepository extends JpaRepository<Agenda, Long> {

    // Para traer todos los bloqueos de un cubículo en una fecha
    List<Agenda> findByCubiculoIdAndFecha(Long cubiculoId, LocalDate fecha);

    // Para traer todos los bloqueos de una peluquería en una fecha (el frontend lo necesitará)
    List<Agenda> findByCubiculoPeluqueriaIdAndFecha(Long peluqueriaId, LocalDate fecha);
}