package com.BarberTime.BarberTime.services;

import com.BarberTime.BarberTime.dto.HorarioAtencionDTO;
import java.time.DayOfWeek;
import java.util.List;

public interface HorarioAtencionService {
    // Guarda o actualiza un bloque horario
    HorarioAtencionDTO.Response guardar(HorarioAtencionDTO.Request request);

    // Obtiene todos los bloques de una peluquería (para el panel del admin)
    List<HorarioAtencionDTO.Response> obtenerPorPeluqueria(Long peluqueriaId);

    // Obtiene los bloques de un día específico (para el calendario del cliente)
    List<HorarioAtencionDTO.Response> obtenerPorPeluqueriaYDia(Long peluqueriaId, DayOfWeek diaSemana);

    // Elimina un bloque (útil si el admin se equivocó o quiere cambiar el horario)
    void eliminar(Long id);
}