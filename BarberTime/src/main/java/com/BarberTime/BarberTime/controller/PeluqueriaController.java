package com.BarberTime.BarberTime.controller;

import com.BarberTime.BarberTime.dto.PeluqueriaDTO;
import com.BarberTime.BarberTime.services.PeluqueriaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/peluquerias")
@RequiredArgsConstructor
//@CrossOrigin(origins = "*")
public class PeluqueriaController {

    private final PeluqueriaService peluqueriaService;

    @PostMapping
    public ResponseEntity<PeluqueriaDTO.Response> crear(@Valid @RequestBody PeluqueriaDTO.Request request) {
        return new ResponseEntity<>(peluqueriaService.crear(request), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<PeluqueriaDTO.Response>> obtenerTodas() {
        return ResponseEntity.ok(peluqueriaService.obtenerTodas());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PeluqueriaDTO.Response> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(peluqueriaService.obtenerPorId(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PeluqueriaDTO.Response> actualizar(
            @PathVariable Long id,
            @RequestBody PeluqueriaDTO.Request request) {
        return ResponseEntity.ok(peluqueriaService.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        peluqueriaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}