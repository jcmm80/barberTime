package com.BarberTime.BarberTime.services.impl;

import com.BarberTime.BarberTime.dto.ProductoDTO;
import com.BarberTime.BarberTime.entity.Categoria;
import com.BarberTime.BarberTime.entity.Producto;
import com.BarberTime.BarberTime.mappers.ProductoMapper;
import com.BarberTime.BarberTime.repository.CategoriaRepository;
import com.BarberTime.BarberTime.repository.ProductoRepository;
import com.BarberTime.BarberTime.services.ProductoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductoServiceImpl implements ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;
    private final ProductoMapper productoMapper;
    // Si tuvieras PeluqueriaRepository, lo inyectarías aquí

    @Override
    public ProductoDTO.Response registrarProducto(ProductoDTO.Request request) {
        Categoria categoria = categoriaRepository.findById(request.categoriaId())
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada"));

        // Aquí buscarías la peluquería si tuvieras el repositorio
        // Peluqueria peluqueria = peluqueriaRepository.findById(request.peluqueriaId()).orElseThrow(...);

        Producto producto = Producto.builder()
                .nombre(request.nombre())
                .stock(request.stock())
                .categoria(categoria)
                // .peluqueria(peluqueria)
                .build();

        return productoMapper.toResponse(productoRepository.save(producto));
    }

    @Override
    public List<ProductoDTO.Response> listarProductos() {
        return productoRepository.findAll().stream()
                .map(productoMapper::toResponse)
                .collect(Collectors.toList());
    }
    @Override
    public List<ProductoDTO.Response> listarPorCategoria(Long categoriaId) {
        return productoRepository.findByCategoriaId(categoriaId).stream()
                .map(productoMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProductoDTO.Response> listarPorPeluqueria(Long peluqueriaId) {
        return productoRepository.findByPeluqueriaId(peluqueriaId).stream()
                .map(productoMapper::toResponse)
                .collect(Collectors.toList());
    }
    @Override
    public ProductoDTO.Response obtenerPorId(Long id) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));
        return productoMapper.toResponse(producto);
    }
    @Override
    public void actualizarNombre(Long id, String nuevoNombre) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));
        producto.setNombre(nuevoNombre);
        productoRepository.save(producto);
    }

    @Override
    public void eliminarProducto(Long id) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

        // 🔥 VALIDACIÓN DE DEPENDENCIAS
        // Aquí debes comprobar si el producto está en alguna venta o compra.
        // Ejemplo (debes ajustarlo a tus repositorios reales de ventas/compras):
        /*
        boolean tieneVentas = detalleVentaRepository.existsByProductoId(id);
        boolean tieneCompras = detalleCompraRepository.existsByProductoId(id);

        if (tieneVentas || tieneCompras) {
            throw new RuntimeException("No se puede eliminar el producto porque tiene ventas o compras asociadas.");
        }
        */

        productoRepository.delete(producto);
    }
}