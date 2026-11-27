package com.BarberTime.BarberTime.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Proveedor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nombre;
    private String nit_documento;
    private String contacto_nombre;
    private String estado;

    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "peluqueria_id")
    private Peluqueria peluqueria;
}