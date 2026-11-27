package com.BarberTime.BarberTime.services.impl;

import com.BarberTime.BarberTime.dto.AtencionDTO;
import com.BarberTime.BarberTime.dto.DetalleAtencionDTO;
import com.BarberTime.BarberTime.entity.*;
import com.BarberTime.BarberTime.mappers.AtencionMapper;
import com.BarberTime.BarberTime.mappers.DetalleAtencionMapper;
import com.BarberTime.BarberTime.repository.*;
import com.BarberTime.BarberTime.services.AtencionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AtencionServiceImpl implements AtencionService {

    private final AtencionRepository atencionRepository;
    private final ClienteRepository clienteRepository;
    private final ServicioRepository servicioRepository;
    private final PeluqueroRepository peluqueroRepository;
    private final CubiculoRepository cubiculoRepository;

    private final AtencionMapper atencionMapper;
    private final DetalleAtencionMapper detalleAtencionMapper;

    // ============================================================
    // HELPER: obtiene el peluquero del usuario autenticado
    // ============================================================
    private Peluquero obtenerPeluqueroPorUsuario(Long usuarioId) {
        if (usuarioId == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "No se pudo identificar al usuario actual."
            );
        }

        // 🔥 SOLUCIÓN AL ERROR: Usamos findById porque Peluquero hereda de Usuario
        return peluqueroRepository.findById(usuarioId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "El usuario actual no está registrado como peluquero."
                ));
    }

    // ============================================================
    // CREAR ATENCIÓN
    // ============================================================
    @Override
    @Transactional
    public AtencionDTO.Response crearAtencion(AtencionDTO.Request request) {
        Atencion atencion = new Atencion();
        atencion.setFecha(request.fecha());
        atencion.setFechaReserva(request.fechaReserva() != null ? request.fechaReserva() : request.fecha());
        atencion.setHoraInicio(request.horaInicio());
        atencion.setEstado(EstadoAtencion.RESERVADA);
        atencion.setDescuento(0.0);

        Cliente cliente = clienteRepository.findById(request.clienteId())
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));
        atencion.setCliente(cliente);

        List<DetalleAtencion> detalles = new ArrayList<>();
        LocalTime horaFinMax = request.horaInicio();

        for (DetalleAtencionDTO.Request detReq : request.detalles()) {
            Servicio servicio = servicioRepository.findById(detReq.servicioId())
                    .orElseThrow(() -> new RuntimeException("Servicio no encontrado"));

            Peluquero peluquero = detReq.peluqueroId() != null
                    ? peluqueroRepository.findById(detReq.peluqueroId()).orElse(null)
                    : null;

            Cubiculo cubiculo = cubiculoRepository.findById(detReq.cubiculoId())
                    .orElseThrow(() -> new RuntimeException("Cubículo no encontrado"));

            DetalleAtencion detalle = detalleAtencionMapper.toEntity(
                    detReq, atencion, servicio, peluquero, cubiculo);

            LocalTime horaFin = detReq.horaInicio()
                    .plusMinutes(servicio.getDuracion() != null ? servicio.getDuracion() : 30);
            detalle.setHoraInicio(detReq.horaInicio());
            detalle.setHoraFin(horaFin);
            detalle.setEstado("PENDIENTE");

            if (horaFin.isAfter(horaFinMax)) {
                horaFinMax = horaFin;
            }
            detalles.add(detalle);
        }

        atencion.setDetalles(detalles);
        atencion.setHoraFin(horaFinMax);

        Atencion guardada = atencionRepository.save(atencion);
        return atencionMapper.toResponse(guardada);
    }

    // ============================================================
    // OBTENER POR ID
    // ============================================================
    @Override
    public AtencionDTO.Response obtenerPorId(Long id) {
        Atencion atencion = atencionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Atención no encontrada"));
        return atencionMapper.toResponse(atencion);
    }

    // ============================================================
    // OBTENER POR PELUQUERÍA Y FECHA
    // ============================================================
    @Override
    public List<AtencionDTO.Response> obtenerPorPeluqueriaYFecha(Long peluqueriaId, LocalDate fecha) {
        return atencionRepository.findByPeluqueriaIdAndFecha(peluqueriaId, fecha)
                .stream()
                .map(atencionMapper::toResponse)
                .collect(Collectors.toList());
    }

    // ============================================================
    // 🔥 INICIAR UN DETALLE DE ATENCIÓN
    // ============================================================
    @Override
    @Transactional
    public void iniciarDetalleAtencion(Long atencionId, Long cubiculoId, LocalTime horaInicio, Long usuarioId) {
        Atencion atencion = atencionRepository.findById(atencionId)
                .orElseThrow(() -> new RuntimeException("Atención no encontrada"));

        // Tolerancia de 1 minuto para evitar fallos por segundos/milisegundos
        DetalleAtencion detalle = atencion.getDetalles().stream()
                .filter(d -> d.getCubiculo() != null && d.getCubiculo().getId().equals(cubiculoId)
                        && Math.abs(Duration.between(d.getHoraInicio(), horaInicio).toMinutes()) < 1)
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Detalle no encontrado al iniciar"));

        // 🔒 Validar / asignar el peluquero que inicia
        Peluquero peluqueroActual = obtenerPeluqueroPorUsuario(usuarioId);

        if (detalle.getPeluquero() != null
                && !detalle.getPeluquero().getId().equals(peluqueroActual.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Solo el peluquero asignado a esta atención puede iniciarla."
            );
        }

        // Si no estaba asignado, queda asignado al que inicia
        if (detalle.getPeluquero() == null) {
            detalle.setPeluquero(peluqueroActual);
        }

        detalle.setEstado("INICIADA");

        if (atencion.getEstado() == EstadoAtencion.RESERVADA) {
            atencion.setEstado(EstadoAtencion.INICIADA);
        }

        atencionRepository.save(atencion);
    }

    // ============================================================
    // 🔥 FINALIZAR UN DETALLE DE ATENCIÓN
    // ============================================================
    @Override
    @Transactional
    public AtencionDTO.Response finalizarDetalleAtencion(
            Long atencionId, Long cubiculoId, LocalTime horaInicio, Long usuarioId) {

        Atencion atencion = atencionRepository.findById(atencionId)
                .orElseThrow(() -> new RuntimeException("Atención no encontrada"));

        LocalTime horaActual = LocalTime.now();

        // Tolerancia de 1 minuto
        DetalleAtencion detalle = atencion.getDetalles().stream()
                .filter(d -> d.getCubiculo() != null && d.getCubiculo().getId().equals(cubiculoId)
                        && Math.abs(Duration.between(d.getHoraInicio(), horaInicio).toMinutes()) < 1)
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Detalle no encontrado al finalizar"));

        // 🔒 VALIDACIÓN CLAVE: solo el peluquero que inició puede finalizar
        Peluquero peluqueroActual = obtenerPeluqueroPorUsuario(usuarioId);

        if (detalle.getPeluquero() == null
                || !detalle.getPeluquero().getId().equals(peluqueroActual.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Solo el peluquero que inició la atención puede finalizarla."
            );
        }

        // 1. Marcamos SOLO este detalle como finalizado
        detalle.setEstado("FINALIZADA");

        // 2. Verificamos si TODOS los detalles de esta atención ya terminaron
        boolean todosFinalizados = atencion.getDetalles().stream()
                .allMatch(d -> "FINALIZADA".equals(d.getEstado()));

        // 3. Si todos terminaron, la atención global pasa a PENDIENTE_PAGO
        if (todosFinalizados) {
            atencion.setEstado(EstadoAtencion.PENDIENTE_PAGO);
            atencion.setHoraFin(horaActual);

            if (atencion.getHoraInicio() != null) {
                LocalDateTime inicio = LocalDateTime.of(atencion.getFecha(), atencion.getHoraInicio());
                LocalDateTime fin = LocalDateTime.of(LocalDate.now(), horaActual);

                if (fin.isBefore(inicio)) {
                    fin = fin.plusDays(1);
                }

                atencion.setDuracionReal((int) Math.max(0, Duration.between(inicio, fin).toMinutes()));
            }
        }

        Atencion guardada = atencionRepository.save(atencion);
        return atencionMapper.toResponse(guardada);
    }

    // ============================================================
    // OBTENER POR ESTADO Y FECHA
    // ============================================================
    @Override
    public List<AtencionDTO.Response> obtenerPorEstadoYFecha(EstadoAtencion estado, LocalDate fecha) {
        return atencionRepository.findByEstadoAndFecha(estado, fecha)
                .stream()
                .map(atencionMapper::toResponse)
                .collect(Collectors.toList());
    }

    // ============================================================
    // CONFIRMAR PAGO
    // ============================================================
    @Override
    @Transactional
    public AtencionDTO.Response confirmarPago(Long id) {
        Atencion atencion = atencionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Atención no encontrada"));

        if (atencion.getEstado() != EstadoAtencion.PENDIENTE_PAGO) {
            throw new RuntimeException("La atención no está pendiente de pago");
        }

        atencion.setEstado(EstadoAtencion.FINALIZADA);
        atencion.setFechaPago(LocalDate.now());
        atencion.setHoraPago(LocalTime.now());

        return atencionMapper.toResponse(atencionRepository.save(atencion));
    }

    // ============================================================
    // CANCELAR ATENCIÓN
    // ============================================================
    @Override
    @Transactional
    public AtencionDTO.Response cancelarAtencion(Long id, String motivo, Long usuarioId) {
        Atencion atencion = atencionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Atención no encontrada"));

        if (atencion.getEstado() == EstadoAtencion.CANCELADA) {
            throw new RuntimeException("La atención ya se encuentra cancelada");
        }
        if (atencion.getEstado() == EstadoAtencion.FINALIZADA) {
            throw new RuntimeException("No se puede cancelar una atención que ya fue finalizada y pagada");
        }

        atencion.setEstado(EstadoAtencion.CANCELADA);
        atencion.setMotivoCancelacion(motivo);
        atencion.setFechaCancelacion(LocalDateTime.now());
        atencion.setUsuarioCancelacionId(usuarioId);

        if (atencion.getDetalles() != null) {
            for (DetalleAtencion detalle : atencion.getDetalles()) {
                detalle.setEstado("CANCELADA");
            }
        }

        Atencion guardada = atencionRepository.save(atencion);
        return atencionMapper.toResponse(guardada);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AtencionDTO.Response> obtenerPorPeluquero(Long peluqueroId) {
        return atencionRepository.findByPeluqueroId(peluqueroId)
                .stream()
                .map(atencionMapper::toResponse)
                .collect(Collectors.toList());
    }
}