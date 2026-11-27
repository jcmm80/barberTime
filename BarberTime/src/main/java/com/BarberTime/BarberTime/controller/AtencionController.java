package com.BarberTime.BarberTime.controller;

import com.BarberTime.BarberTime.dto.AtencionDTO;
import com.BarberTime.BarberTime.entity.EstadoAtencion;
import com.BarberTime.BarberTime.services.AtencionService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/api/atenciones")
@RequiredArgsConstructor
public class AtencionController {

    private final AtencionService atencionService;

    @PostMapping
    public ResponseEntity<AtencionDTO.Response> crearAtencion(@RequestBody AtencionDTO.Request request) {
        return new ResponseEntity<>(atencionService.crearAtencion(request), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AtencionDTO.Response> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(atencionService.obtenerPorId(id));
    }

    @GetMapping("/peluqueria/{peluqueriaId}/fecha")
    public ResponseEntity<List<AtencionDTO.Response>> obtenerPorPeluqueriaYFecha(
            @PathVariable Long peluqueriaId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return ResponseEntity.ok(atencionService.obtenerPorPeluqueriaYFecha(peluqueriaId, fecha));
    }

    @PutMapping("/{id}/iniciar-detalle")
    public ResponseEntity<Void> iniciarDetalle(
            @PathVariable Long id,
            @RequestParam Long cubiculoId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime horaInicio,
            @RequestParam Long usuarioId) {          // 🔒 quién inicia
        atencionService.iniciarDetalleAtencion(id, cubiculoId, horaInicio, usuarioId);
        return ResponseEntity.ok().build();
    }

    // 🔒 Añadimos usuarioId para validar que sea el mismo peluquero
    @PutMapping("/{id}/finalizar-detalle")
    public ResponseEntity<AtencionDTO.Response> finalizarDetalle(
            @PathVariable Long id,
            @RequestParam Long cubiculoId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime horaInicio,
            @RequestParam Long usuarioId) {
        return ResponseEntity.ok(
                atencionService.finalizarDetalleAtencion(id, cubiculoId, horaInicio, usuarioId)
        );
    }

    @GetMapping("/estado/{estado}/fecha")
    public ResponseEntity<List<AtencionDTO.Response>> obtenerPorEstadoYFecha(
            @PathVariable EstadoAtencion estado,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return ResponseEntity.ok(atencionService.obtenerPorEstadoYFecha(estado, fecha));
    }

    @PutMapping("/{id}/confirmar-pago")
    public ResponseEntity<AtencionDTO.Response> confirmarPago(@PathVariable Long id) {
        return ResponseEntity.ok(atencionService.confirmarPago(id));
    }

    @PutMapping("/{id}/cancelar")
    public ResponseEntity<AtencionDTO.Response> cancelarAtencion(
            @PathVariable Long id,
            @RequestBody AtencionDTO.CancelarAtencionRequest request) {

        AtencionDTO.Response response = atencionService.cancelarAtencion(
                id,
                request.motivo(),
                request.usuarioId()
        );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/peluquero/{peluqueroId}")
    public ResponseEntity<List<AtencionDTO.Response>> obtenerPorPeluquero(@PathVariable Long peluqueroId) {
        return ResponseEntity.ok(atencionService.obtenerPorPeluquero(peluqueroId));
    }

}