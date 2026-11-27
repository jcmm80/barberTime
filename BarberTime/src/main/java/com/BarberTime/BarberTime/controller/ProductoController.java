package com.BarberTime.BarberTime.controller;

import com.BarberTime.BarberTime.dto.ProductoDTO;
import com.BarberTime.BarberTime.services.ProductoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/productos")
@RequiredArgsConstructor
public class ProductoController {

    private final ProductoService productoService;

    @PostMapping
    public ResponseEntity<ProductoDTO.Response> crear(@RequestBody ProductoDTO.Request request) {
        return new ResponseEntity<>(productoService.registrarProducto(request), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<ProductoDTO.Response>> listar(
            @RequestParam(required = false) Long categoriaId,
            @RequestParam(required = false) Long peluqueriaId) {

        if (categoriaId != null) {
            return ResponseEntity.ok(productoService.listarPorCategoria(categoriaId));
        }
        if (peluqueriaId != null) {
            return ResponseEntity.ok(productoService.listarPorPeluqueria(peluqueriaId));
        }
        return ResponseEntity.ok(productoService.listarProductos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductoDTO.Response> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(productoService.obtenerPorId(id));
    }
}