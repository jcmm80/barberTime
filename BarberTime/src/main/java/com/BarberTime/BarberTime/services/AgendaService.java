package com.BarberTime.BarberTime.services;

import com.BarberTime.BarberTime.dto.AgendaDTO;
import java.time.LocalDate;
import java.util.List;

public interface AgendaService {
    AgendaDTO.Response crear(AgendaDTO.Request request);
    List<AgendaDTO.Response> obtenerPorPeluqueriaYFecha(Long peluqueriaId, LocalDate fecha);
    List<AgendaDTO.Response> obtenerPorCubiculoYFecha(Long cubiculoId, LocalDate fecha);
    void eliminar(Long id);
}