package com.BarberTime.BarberTime.dto;

public class ServicioDTO {

    public record Request(
            String nombre,
            String descripcion,
            Double precio,
            Integer duracion,
            Integer complejidad,
            Boolean requiereLavado,
            Boolean requiereProductos,
            Double porcentajeComision,
            Long peluqueriaId
    ) {}

    public record Response(
            Long id,
            String nombre,
            String descripcion,
            Double precio,
            Integer duracion,
            Boolean requiereLavado,
            String estado,
            Long peluqueriaId
    ) {}
}