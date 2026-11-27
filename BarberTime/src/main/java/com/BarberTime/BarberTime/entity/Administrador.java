package com.BarberTime.BarberTime.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "administradores")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class Administrador extends Usuario {

    private String codigo;
    private String nombre;
    private String apellido;
    private String telefono;

    @ManyToOne
    @JoinColumn(name = "peluqueria_id")
    private Peluqueria peluqueria;
}