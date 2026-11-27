package com.BarberTime.BarberTime.controller;

import com.BarberTime.BarberTime.dto.AdministradorDTO;
import com.BarberTime.BarberTime.services.AdministradorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/administradores")
@RequiredArgsConstructor
//@CrossOrigin(origins = "*")
public class AdministradorController {

    private final AdministradorService administradorService;

    @PostMapping
    public ResponseEntity<AdministradorDTO.Response> crear(@RequestBody AdministradorDTO.Request request) {
        return new ResponseEntity<>(administradorService.crear(request), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AdministradorDTO.Response> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(administradorService.obtenerPorId(id));
    }

    @GetMapping("/peluqueria/{peluqueriaId}")
    public ResponseEntity<List<AdministradorDTO.Response>> obtenerPorPeluqueria(@PathVariable Long peluqueriaId) {
        return ResponseEntity.ok(administradorService.obtenerPorPeluqueria(peluqueriaId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        administradorService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
    @PutMapping("/{id}")
    public ResponseEntity<AdministradorDTO.Response> actualizar(
            @PathVariable Long id,
            @RequestBody AdministradorDTO.Request request) {
        return ResponseEntity.ok(administradorService.actualizar(id, request));
    }

}