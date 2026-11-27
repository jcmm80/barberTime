package com.BarberTime.BarberTime.controller;

import com.BarberTime.BarberTime.dto.LicenciaDTO;
import com.BarberTime.BarberTime.services.LicenciaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/licencias")
@RequiredArgsConstructor
//@CrossOrigin(origins = "*")
public class LicenciaController {

    private final LicenciaService licenciaService;

    @PostMapping
    public ResponseEntity<LicenciaDTO.Response> crear(@RequestBody LicenciaDTO.Request request) {
        return new ResponseEntity<>(licenciaService.crear(request), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<LicenciaDTO.Response> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(licenciaService.obtenerPorId(id));
    }

    @GetMapping("/peluqueria/{peluqueriaId}")
    public ResponseEntity<List<LicenciaDTO.Response>> obtenerPorPeluqueria(@PathVariable Long peluqueriaId) {
        return ResponseEntity.ok(licenciaService.obtenerPorPeluqueria(peluqueriaId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<LicenciaDTO.Response> actualizar(
            @PathVariable Long id,
            @RequestBody LicenciaDTO.Request request) {
        return ResponseEntity.ok(licenciaService.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        licenciaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}