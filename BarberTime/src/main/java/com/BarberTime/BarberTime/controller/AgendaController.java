package com.BarberTime.BarberTime.controller;

import com.BarberTime.BarberTime.dto.AgendaDTO;
import com.BarberTime.BarberTime.services.AgendaService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/agendas")
@RequiredArgsConstructor
//@CrossOrigin(origins = "*") // Si usas el proxy de Angular, no estrictamente necesario, pero bueno tenerlo
public class AgendaController {

    private final AgendaService agendaService;

    @PostMapping
    public ResponseEntity<AgendaDTO.Response> crear(@RequestBody AgendaDTO.Request request) {
        return new ResponseEntity<>(agendaService.crear(request), HttpStatus.CREATED);
    }

    // Endpoint vital para el calendario del Frontend
    @GetMapping("/peluqueria/{peluqueriaId}")
    public ResponseEntity<List<AgendaDTO.Response>> obtenerPorPeluqueriaYFecha(
            @PathVariable Long peluqueriaId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return ResponseEntity.ok(agendaService.obtenerPorPeluqueriaYFecha(peluqueriaId, fecha));
    }

    @GetMapping("/cubiculo/{cubiculoId}")
    public ResponseEntity<List<AgendaDTO.Response>> obtenerPorCubiculoYFecha(
            @PathVariable Long cubiculoId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return ResponseEntity.ok(agendaService.obtenerPorCubiculoYFecha(cubiculoId, fecha));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        agendaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}