package com.BarberTime.BarberTime.controller;

import com.BarberTime.BarberTime.dto.CajaDTO;
import com.BarberTime.BarberTime.services.CajaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cajas")
@RequiredArgsConstructor
public class CajaController {

    private final CajaService cajaService;

    @PostMapping("/abrir")
    public ResponseEntity<CajaDTO.Response> abrir(@RequestBody CajaDTO.Request request) {
        return new ResponseEntity<>(cajaService.abrirCaja(request), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<CajaDTO.Response>> listar() {
        return ResponseEntity.ok(cajaService.listarCajas());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CajaDTO.Response> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(cajaService.obtenerPorId(id));
    }

    @PutMapping("/{id}/cerrar")
    public ResponseEntity<CajaDTO.Response> cerrar(@PathVariable Long id, @RequestBody CajaDTO.Request request) {
        return ResponseEntity.ok(cajaService.cerrarCaja(id, request));
    }
}