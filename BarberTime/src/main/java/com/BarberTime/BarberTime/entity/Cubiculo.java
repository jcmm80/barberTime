package com.BarberTime.BarberTime.entity;


import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "cubiculos")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Cubiculo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String codigo; // El diagrama dice 'codigo' y luego 'id', usaré ID como PK y codigo como atributo único
    private String tipo;
    private Boolean tieneEspejo;
    private Boolean tieneLavacabezas;
    private String estado;
    private String nombre;

    @ManyToOne
    @JoinColumn(name = "peluqueria_id")
    private Peluqueria peluqueria;
}