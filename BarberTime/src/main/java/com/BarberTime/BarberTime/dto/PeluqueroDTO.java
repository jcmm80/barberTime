package com.BarberTime.BarberTime.dto;

import java.time.LocalDate;

public class PeluqueroDTO {

    public record Request(
            String login,
            String password,
            String email,
            String nombre,
            String apellido,
            String identificacion,
            String telefono,
            String especialidad,
            LocalDate fechaIngreso,
            Long peluqueriaId,
            Integer pcomision // <-- AGREGADO
    ) {}

    public record Response(
            Long id,
            String login,
            String nombre,
            String apellido,
            String email,
            String identificacion,
            String telefono,
            String especialidad,
            Double puntajePromedio,
            Long peluqueriaId,
            String peluqueriaNombre,
            Integer pcomision // <-- AGREGADO
    ) {}
}