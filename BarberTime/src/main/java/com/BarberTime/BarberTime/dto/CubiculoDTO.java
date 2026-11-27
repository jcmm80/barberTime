package com.BarberTime.BarberTime.dto;

public class CubiculoDTO {

    public record Request(
            String codigo,
            String tipo,
            Boolean tieneEspejo,
            Boolean tieneLavacabezas,
            String nombre,
            String estado,
            Long peluqueriaId
    ) {}

    public record Response(
            Long id,
            String codigo,
            String tipo,
            Boolean tieneEspejo,
            Boolean tieneLavacabezas,
            String nombre,
            String estado,
            Long peluqueriaId
    ) {}
}