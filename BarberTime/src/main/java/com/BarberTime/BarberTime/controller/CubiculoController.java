package com.BarberTime.BarberTime.controller;

import com.BarberTime.BarberTime.dto.CubiculoDTO;
import com.BarberTime.BarberTime.services.CubiculoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cubiculos")
@RequiredArgsConstructor
//@CrossOrigin(origins = "*")
public class CubiculoController {

    private final CubiculoService cubiculoService;

    @PostMapping
    public ResponseEntity<CubiculoDTO.Response> crear(@RequestBody CubiculoDTO.Request request) {
        return new ResponseEntity<>(cubiculoService.crear(request), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CubiculoDTO.Response> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(cubiculoService.obtenerPorId(id));
    }

    @GetMapping("/peluqueria/{peluqueriaId}")
    public ResponseEntity<List<CubiculoDTO.Response>> obtenerPorPeluqueria(@PathVariable Long peluqueriaId) {
        return ResponseEntity.ok(cubiculoService.obtenerPorPeluqueria(peluqueriaId));
    }

    // Endpoint para ver solo los cubículos libres
    @GetMapping("/peluqueria/{peluqueriaId}/disponibles")
    public ResponseEntity<List<CubiculoDTO.Response>> obtenerDisponibles(@PathVariable Long peluqueriaId) {
        return ResponseEntity.ok(cubiculoService.obtenerDisponiblesPorPeluqueria(peluqueriaId));
    }

    // Endpoint para cambiar el estado (ej. si se ocupó o se dañó el espejo)
    @PatchMapping("/{id}/estado")
    public ResponseEntity<CubiculoDTO.Response> actualizarEstado(
            @PathVariable Long id,
            @RequestParam String nuevoEstado) {
        return ResponseEntity.ok(cubiculoService.actualizarEstado(id, nuevoEstado));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        cubiculoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}