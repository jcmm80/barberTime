package com.BarberTime.BarberTime.controller;

import com.BarberTime.BarberTime.dto.HorarioAtencionDTO;
import com.BarberTime.BarberTime.services.HorarioAtencionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.DayOfWeek;
import java.util.List;

@RestController
@RequestMapping("/api/horarios")
@RequiredArgsConstructor
//@CrossOrigin(origins = "*")
public class HorarioAtencionController {

    private final HorarioAtencionService horarioService;

    @PostMapping
    public ResponseEntity<HorarioAtencionDTO.Response> crear(@RequestBody HorarioAtencionDTO.Request request) {
        return new ResponseEntity<>(horarioService.guardar(request), HttpStatus.CREATED);
    }

    // Endpoint para que el administrador vea toda su configuración semanal
    @GetMapping("/peluqueria/{peluqueriaId}")
    public ResponseEntity<List<HorarioAtencionDTO.Response>> obtenerPorPeluqueria(@PathVariable Long peluqueriaId) {
        return ResponseEntity.ok(horarioService.obtenerPorPeluqueria(peluqueriaId));
    }

    // Endpoint vital para el calendario del cliente (ej: /api/horarios/peluqueria/1/dia?dia=LUNES)
    @GetMapping("/peluqueria/{peluqueriaId}/dia")
    public ResponseEntity<List<HorarioAtencionDTO.Response>> obtenerPorDia(
            @PathVariable Long peluqueriaId,
            @RequestParam DayOfWeek dia) {
        return ResponseEntity.ok(horarioService.obtenerPorPeluqueriaYDia(peluqueriaId, dia));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        horarioService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}