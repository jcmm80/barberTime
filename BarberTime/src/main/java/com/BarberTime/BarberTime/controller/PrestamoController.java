package com.BarberTime.BarberTime.controller;

import com.BarberTime.BarberTime.dto.PrestamoDTO;
import com.BarberTime.BarberTime.services.PrestamoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/prestamos")
@RequiredArgsConstructor
public class PrestamoController {

    private final PrestamoService prestamoService;

    @PostMapping
    public ResponseEntity<PrestamoDTO.Response> crear(@RequestBody PrestamoDTO.Request request) {
        return new ResponseEntity<>(prestamoService.crearPrestamo(request), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PrestamoDTO.Response> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(prestamoService.obtenerPorId(id));
    }

    @GetMapping("/peluquero/{empleadoId}")
    public ResponseEntity<List<PrestamoDTO.Response>> obtenerPorPeluquero(@PathVariable Long empleadoId) {
        return ResponseEntity.ok(prestamoService.obtenerPorPeluquero(empleadoId));
    }

    @PutMapping("/{id}/anular")
    public ResponseEntity<PrestamoDTO.Response> anular(@PathVariable Long id) {
        return ResponseEntity.ok(prestamoService.anularPrestamo(id));
    }


    @GetMapping
    public ResponseEntity<List<PrestamoDTO.Response>> obtenerTodos() {
        return ResponseEntity.ok(prestamoService.obtenerTodos());
    }

    @PutMapping("/{id}/aprobar")
    public ResponseEntity<PrestamoDTO.Response> aprobar(@PathVariable Long id) {
        return ResponseEntity.ok(prestamoService.aprobarPrestamo(id));
    }

    @PutMapping("/{id}/rechazar")
    public ResponseEntity<PrestamoDTO.Response> rechazar(@PathVariable Long id) {
        return ResponseEntity.ok(prestamoService.rechazarPrestamo(id));
    }

}