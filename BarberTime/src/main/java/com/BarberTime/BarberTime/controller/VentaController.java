package com.BarberTime.BarberTime.controller;

import com.BarberTime.BarberTime.dto.VentaDTO;
import com.BarberTime.BarberTime.services.VentaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ventas")
@RequiredArgsConstructor
public class VentaController {

    private final VentaService ventaService;

    @PostMapping
    public ResponseEntity<VentaDTO.Response> registrar(@RequestBody VentaDTO.Request request) {
        return new ResponseEntity<>(ventaService.registrarVenta(request), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<VentaDTO.Response>> listar() {
        return ResponseEntity.ok(ventaService.listarVentas());
    }

    @GetMapping("/{id}")
    public ResponseEntity<VentaDTO.Response> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(ventaService.obtenerPorId(id));
    }

    @PutMapping("/{id}/anular")
    public ResponseEntity<Void> anular(@PathVariable Long id) {
        ventaService.anularVenta(id);
        return ResponseEntity.ok().build();
    }
}