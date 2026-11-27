package com.BarberTime.BarberTime.services;

import com.BarberTime.BarberTime.dto.AtencionDTO;
import com.BarberTime.BarberTime.entity.EstadoAtencion;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface AtencionService {
    AtencionDTO.Response crearAtencion(AtencionDTO.Request request);
    AtencionDTO.Response obtenerPorId(Long id);
    List<AtencionDTO.Response> obtenerPorPeluqueriaYFecha(Long peluqueriaId, LocalDate fecha);

    void iniciarDetalleAtencion(Long atencionId, Long cubiculoId, LocalTime horaInicio, Long usuarioId);
    AtencionDTO.Response finalizarDetalleAtencion(Long atencionId, Long cubiculoId, LocalTime horaInicio, Long usuarioId);

    List<AtencionDTO.Response> obtenerPorEstadoYFecha(EstadoAtencion estado, LocalDate fecha);
    AtencionDTO.Response confirmarPago(Long id);
    AtencionDTO.Response cancelarAtencion(Long id, String motivo, Long usuarioId);

    // 🔥 NUEVO MÉTODO
    List<AtencionDTO.Response> obtenerPorPeluquero(Long peluqueroId);
}