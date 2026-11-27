package com.BarberTime.BarberTime.dto;

public class CategoriaDTO {

    public record Request(
            String descripcion,
            Long peluqueriaId
    ) {}

    public record Response(
            Long id,
            String descripcion,
            Long peluqueriaId,
            String peluqueriaNombre
    ) {}
}