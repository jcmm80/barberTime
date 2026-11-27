package com.BarberTime.BarberTime.controller;

import com.BarberTime.BarberTime.dto.ProveedorDTO;
import com.BarberTime.BarberTime.services.ProveedorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/proveedores")
@RequiredArgsConstructor
public class ProveedorController {

    private final ProveedorService proveedorService;

    @PostMapping
    public ResponseEntity<ProveedorDTO.Response> crear(@RequestBody ProveedorDTO.Request request) {
        return new ResponseEntity<>(proveedorService.registrarProveedor(request), HttpStatus.CREATED);
    }

   /* @GetMapping
    public ResponseEntity<List<ProveedorDTO.Response>> listar() {
        return ResponseEntity.ok(proveedorService.listarProveedores());
    }*/

    @GetMapping("/{id}")
    public ResponseEntity<ProveedorDTO.Response> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(proveedorService.obtenerPorId(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProveedorDTO.Response> actualizar(@PathVariable Long id, @RequestBody ProveedorDTO.Request request) {
        return ResponseEntity.ok(proveedorService.actualizarProveedor(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        try {
            proveedorService.eliminarProveedor(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build(); // Error si tiene compras
        }
    }

    @GetMapping
    public ResponseEntity<List<ProveedorDTO.Response>> listar(@RequestParam(required = false) Long peluqueriaId) {
        if (peluqueriaId != null) {
            return ResponseEntity.ok(proveedorService.listarPorPeluqueria(peluqueriaId));
        }
        return ResponseEntity.ok(proveedorService.listarProveedores());
    }


}