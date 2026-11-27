package com.BarberTime.BarberTime.controller;

import com.BarberTime.BarberTime.dto.ServicioDTO;
import com.BarberTime.BarberTime.services.ServicioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/servicios")
@RequiredArgsConstructor
//@CrossOrigin(origins = "*")
public class ServicioController {

    private final ServicioService servicioService;

    @PostMapping
    public ResponseEntity<ServicioDTO.Response> crear(@RequestBody ServicioDTO.Request request) {
        return new ResponseEntity<>(servicioService.crear(request), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ServicioDTO.Response> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(servicioService.obtenerPorId(id));
    }

    @GetMapping("/peluqueria/{peluqueriaId}")
    public ResponseEntity<List<ServicioDTO.Response>> obtenerPorPeluqueria(@PathVariable Long peluqueriaId) {
        return ResponseEntity.ok(servicioService.obtenerPorPeluqueria(peluqueriaId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ServicioDTO.Response> actualizar(
            @PathVariable Long id,
            @RequestBody ServicioDTO.Request request) {
        return ResponseEntity.ok(servicioService.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        servicioService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}