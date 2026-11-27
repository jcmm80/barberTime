package com.BarberTime.BarberTime.services;

import com.BarberTime.BarberTime.dto.ProductoDTO;
import java.util.List;

public interface ProductoService {
    ProductoDTO.Response registrarProducto(ProductoDTO.Request request);
    List<ProductoDTO.Response> listarProductos();
    ProductoDTO.Response obtenerPorId(Long id);
    List<ProductoDTO.Response> listarPorCategoria(Long categoriaId);
    List<ProductoDTO.Response> listarPorPeluqueria(Long peluqueriaId);
    void actualizarNombre(Long id, String nuevoNombre);
    void eliminarProducto(Long id);
}