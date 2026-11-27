package com.BarberTime.BarberTime.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "abonos")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Abono {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Double montoAbono;
    private Double saldoAnterior;
    private LocalDate fechaAbono;
    private Double saldoNuevo;

    // Relación con Prestamo (Muchos abonos pertenecen a un préstamo)
    @ManyToOne
    @JoinColumn(name = "prestamo_id")
    private Prestamo prestamo;
}