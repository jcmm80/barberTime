package com.BarberTime.BarberTime.entity;
// imports...
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Caja {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "peluqueria_id")
    private Peluqueria peluqueria;

    private Double base_inicial_efectivo;
    private LocalDate fecha;
    private String estado;
    private Double total_ventas_productos;
    private Double total_propinas_recaudadas;
    private Integer total_atenciones;
    private Double total_comisiones_generadas;
    private LocalTime hora_apertura;
    private LocalTime hora_cierre;
}