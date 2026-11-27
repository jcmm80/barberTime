package com.BarberTime.BarberTime.controller;

import com.BarberTime.BarberTime.dto.CategoriaDTO;
import com.BarberTime.BarberTime.services.CategoriaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categorias")
@RequiredArgsConstructor
public class CategoriaController {

    private final CategoriaService categoriaService;

    @PostMapping
    public ResponseEntity<CategoriaDTO.Response> crear(@RequestBody CategoriaDTO.Request request) {
        return new ResponseEntity<>(categoriaService.registrarCategoria(request), HttpStatus.CREATED);
    }


    @GetMapping
    public ResponseEntity<List<CategoriaDTO.Response>> listar(@RequestParam(required = false) Long peluqueriaId) {
        if (peluqueriaId != null) {
            return ResponseEntity.ok(categoriaService.listarPorPeluqueria(peluqueriaId));
        }
        return ResponseEntity.ok(categoriaService.listarCategorias());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoriaDTO.Response> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(categoriaService.obtenerPorId(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CategoriaDTO.Response> actualizar(@PathVariable Long id, @RequestBody CategoriaDTO.Request request) {
        return ResponseEntity.ok(categoriaService.actualizarCategoria(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        categoriaService.eliminarCategoria(id);
        return ResponseEntity.noContent().build();
    }
}