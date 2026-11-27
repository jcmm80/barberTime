package com.BarberTime.BarberTime.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "prestamos")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Prestamo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String metodoEntrega;
    private LocalDate fechaPrestamo;
    private String concepto;
    private Double montoTotal;
    private Double montoAbonado;
    @Enumerated(EnumType.STRING)
    @Column(name = "estado")
    private EstadoPrestamo estado;
    private Double valorCuotaSugerida;
    private Integer numeroCuotas;

    // Relación con Peluquero (Muchos préstamos para un peluquero)
    @ManyToOne
    @JoinColumn(name = "peluquero_id")
    private Peluquero empleado;

    // Relación con Abonos (Un préstamo tiene muchos abonos)
    @OneToMany(mappedBy = "prestamo", cascade = CascadeType.ALL)
    private List<Abono> abonos;
}