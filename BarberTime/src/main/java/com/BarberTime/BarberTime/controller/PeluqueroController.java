package com.BarberTime.BarberTime.controller;

import com.BarberTime.BarberTime.dto.PeluqueroDTO;
import com.BarberTime.BarberTime.services.PeluqueroService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/peluqueros")
@RequiredArgsConstructor
public class PeluqueroController {

    private final PeluqueroService peluqueroService;

    @PostMapping
    public ResponseEntity<PeluqueroDTO.Response> crear(@RequestBody PeluqueroDTO.Request request) {
        return new ResponseEntity<>(peluqueroService.crear(request), HttpStatus.CREATED);
    }

    @GetMapping("/peluqueria/{peluqueriaId}")
    public ResponseEntity<List<PeluqueroDTO.Response>> obtenerPorPeluqueria(@PathVariable Long peluqueriaId) {
        return ResponseEntity.ok(peluqueroService.obtenerPorPeluqueria(peluqueriaId));
    }

    // NUEVO: Obtener por ID (Vital para la sesión y el perfil)
    @GetMapping("/{id}")
    public ResponseEntity<PeluqueroDTO.Response> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(peluqueroService.obtenerPorId(id));
    }

    // NUEVO: Eliminar (si lo requieres en el CRUD)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        peluqueroService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<PeluqueroDTO.Response> actualizar(@PathVariable Long id, @RequestBody PeluqueroDTO.Request request) {
        return ResponseEntity.ok(peluqueroService.actualizar(id, request));
    }


}