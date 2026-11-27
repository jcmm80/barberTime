package com.BarberTime.BarberTime.controller;

import com.BarberTime.BarberTime.dto.AbonoDTO;
import com.BarberTime.BarberTime.services.AbonoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/abonos")
@RequiredArgsConstructor
public class AbonoController {

    private final AbonoService abonoService;

    @PostMapping
    public ResponseEntity<AbonoDTO.Response> registrarAbono(@RequestBody AbonoDTO.Request request) {
        return new ResponseEntity<>(abonoService.registrarAbono(request), HttpStatus.CREATED);
    }

    @GetMapping("/prestamo/{prestamoId}")
    public ResponseEntity<List<AbonoDTO.Response>> obtenerPorPrestamo(@PathVariable Long prestamoId) {
        return ResponseEntity.ok(abonoService.obtenerPorPrestamo(prestamoId));
    }
}