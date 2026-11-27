package com.BarberTime.BarberTime.dto;

public class ProductoDTO {
    public record Request(String nombre, Integer stock, Long categoriaId, Long peluqueriaId) {}
    public record Response(Long id, String nombre, Integer stock, Long categoriaId, String categoriaNombre, Long peluqueriaId) {}
    public record UpdateRequest(String nombre) {}
}