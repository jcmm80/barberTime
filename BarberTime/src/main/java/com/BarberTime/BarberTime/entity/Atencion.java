package com.BarberTime.BarberTime.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Entity
@Table(name = "atenciones")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Atencion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalTime horaInicio;
    private LocalTime horaFin;

    // CAMBIO: Ahora usamos el Enum. Se guardará como texto ("INICIADA") en la BD.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoAtencion estado;

    private LocalDate fecha;
    private LocalDate fechaReserva;
    private String numero;
    private Integer duracionReal;
    private Double descuento;
    private LocalDate fechaPago;
    private LocalTime horaPago;

    private String motivoCancelacion;
    private LocalDateTime fechaCancelacion;
    private Long usuarioCancelacionId;

    // getters y setters generados por Lombok (@Data)

    @ManyToOne
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;

    @OneToMany(mappedBy = "atencion", cascade = CascadeType.ALL)
    private List<DetalleAtencion> detalles;
}