package com.BarberTime.BarberTime.entity;
// imports...
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Entity @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Venta {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "cliente_id")
    private Cliente cliente;

    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "atencion_id")
    private Atencion atencion; // Puede ser nulo

    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "peluqueria_id")
    private Peluqueria peluqueria;

    private String estado;
    private Double propina_total;
    private Double total_pagar;
    private LocalDateTime fecha_cierre;
    private LocalDateTime fecha_creacion;
    private LocalDateTime fecha_revision;
    private String numero_comprobante;



    @OneToMany(mappedBy = "venta", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetalleVenta> detalles;
}

