package com.BarberTime.BarberTime.dto;

public class ProveedorDTO {
    public record Request(
            String nombre,
            String nit_documento,
            String contacto_nombre,
            String estado,
            Long peluqueriaId
    ) {}

    public record Response(
            Long id,
            String nombre,
            String nit_documento,
            String contacto_nombre,
            String estado,
            Long peluqueriaId
    ) {}
}