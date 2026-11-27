package com.BarberTime.BarberTime.controller;

import com.BarberTime.BarberTime.dto.CompraDTO;
import com.BarberTime.BarberTime.services.CompraService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/compras")
@RequiredArgsConstructor
public class CompraController {

    private final CompraService compraService;

    @PostMapping
    public ResponseEntity<CompraDTO.Response> registrar(@RequestBody CompraDTO.Request request) {
        return new ResponseEntity<>(compraService.registrarCompra(request), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<CompraDTO.Response>> listar() {
        return ResponseEntity.ok(compraService.listarCompras());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CompraDTO.Response> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(compraService.obtenerPorId(id));
    }
}