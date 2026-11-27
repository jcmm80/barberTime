package com.BarberTime.BarberTime.controller;

import com.BarberTime.BarberTime.dto.AgendaDTO;
import com.BarberTime.BarberTime.dto.AtencionDTO;
import com.BarberTime.BarberTime.dto.HorarioAtencionDTO;
import com.BarberTime.BarberTime.dto.PanelEventoDTO;
import com.BarberTime.BarberTime.entity.EstadoAtencion;
import com.BarberTime.BarberTime.services.*;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/operaciones")
@RequiredArgsConstructor
public class OperacionController {

    private final HorarioAtencionService horarioService;
    private final AgendaService agendaService;
    private final AtencionService atencionService;
    private final CubiculoService cubiculoService;

    @GetMapping("/panel")
    public ResponseEntity<List<PanelEventoDTO.Response>> obtenerPanelDelDia(
            @RequestParam Long peluqueriaId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {

        List<PanelEventoDTO.Response> eventos = new ArrayList<>();

        DayOfWeek diaSemana = fecha.getDayOfWeek();
        List<HorarioAtencionDTO.Response> horarios = horarioService.obtenerPorPeluqueriaYDia(peluqueriaId, diaSemana);
        boolean estaCerrado = horarios.isEmpty() || !horarios.get(0).activo();

        LocalTime apertura = LocalTime.of(8, 0);
        LocalTime cierre = LocalTime.of(20, 0);

        var cubiculos = cubiculoService.obtenerPorPeluqueria(peluqueriaId);
        List<AgendaDTO.Response> agendas = agendaService.obtenerPorPeluqueriaYFecha(peluqueriaId, fecha);
        List<AtencionDTO.Response> atenciones = atencionService.obtenerPorPeluqueriaYFecha(peluqueriaId, fecha);

        LocalDateTime ahora = LocalDateTime.now();

        // 1. SI EL LOCAL ESTÁ CERRADO, BLOQUEAMOS TODO EL DÍA
        if (estaCerrado) {
            for (var cub : cubiculos) {
                eventos.add(new PanelEventoDTO.Response(
                        cub.id(), cub.nombre(), apertura, cierre,
                        "BLOQUEADO", null, null, "Local Cerrado", null, null, null,
                        null, null, null, null, null, null
                ));
            }
            return ResponseEntity.ok(eventos);
        }

        // 2. AGREGAMOS LOS BLOQUEOS MANUALES (AGENDAS)
        for (var agenda : agendas) {
            String nombreCub = cubiculos.stream()
                    .filter(c -> c.id().equals(agenda.cubiculoId()))
                    .map(c -> c.nombre())
                    .findFirst().orElse("Cubículo");

            eventos.add(new PanelEventoDTO.Response(
                    agenda.cubiculoId(),
                    nombreCub,
                    agenda.horaInicio(),
                    agenda.horaFin(),
                    "BLOQUEADO",
                    null,
                    null,
                    agenda.motivo(),
                    null,
                    null,
                    null,
                    null,
                    null,
                    agenda.horaInicio(),
                    agenda.horaFin(),
                    null,
                    null
            ));
        }

        // 3. AGREGAMOS LAS ATENCIONES (CITAS)
        for (var atencion : atenciones) {
            if (atencion.estado() == EstadoAtencion.CANCELADA) continue;

            for (var detalle : atencion.detalles()) {
                if (detalle.cubiculoId() == null) continue;

                String nombreCub = cubiculos.stream()
                        .filter(c -> c.id().equals(detalle.cubiculoId()))
                        .map(c -> c.nombre())
                        .findFirst().orElse("Cubículo");

                String estadoAtencionVisual = "RESERVADA";
                String estadoDetalle = detalle.estado();

                if ("PENDIENTE".equalsIgnoreCase(estadoDetalle) || "RESERVADA".equalsIgnoreCase(estadoDetalle)) {
                    estadoAtencionVisual = "RESERVADA";
                } else if ("INICIADA".equalsIgnoreCase(estadoDetalle)) {
                    estadoAtencionVisual = "INICIADA";
                } else if ("FINALIZADA".equalsIgnoreCase(estadoDetalle)) {
                    if (atencion.estado() == EstadoAtencion.FINALIZADA) {
                        estadoAtencionVisual = "PAGADA"; // Pintar de gris
                    } else {
                        estadoAtencionVisual = "PENDIENTE_PAGO"; // Pintar de morado
                    }
                } else {
                    estadoAtencionVisual = atencion.estado().name();
                }

                // Calcular minutos restantes (solo si está iniciada y no ha terminado)
                Integer minRestantes = null;
                if ("INICIADA".equals(estadoAtencionVisual) && detalle.horaFin() != null) {
                    LocalDateTime finDetalle = LocalDateTime.of(fecha, detalle.horaFin());
                    if (ahora.isBefore(finDetalle)) {
                        minRestantes = (int) Duration.between(ahora, finDetalle).toMinutes();
                    }
                }

                eventos.add(new PanelEventoDTO.Response(
                        detalle.cubiculoId(),
                        nombreCub,
                        detalle.horaInicio(),
                        detalle.horaFin(),
                        "OCUPADO",
                        estadoAtencionVisual,
                        atencion.id(),
                        atencion.clienteNombre(),
                        detalle.servicioNombre(),
                        detalle.peluqueroId(),
                        detalle.peluqueroNombre(),
                        minRestantes,
                        atencion.duracionReal(),
                        detalle.horaInicio(),
                        detalle.horaFin(),
                        atencion.horaFin(),
                        atencion.horaPago()
                ));
            }
        }

        return ResponseEntity.ok(eventos);
    }
}