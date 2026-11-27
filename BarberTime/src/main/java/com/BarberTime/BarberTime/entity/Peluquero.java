package com.BarberTime.BarberTime.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "peluqueros")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class Peluquero extends Usuario {

    private String nombre;
    private String apellido;
    private String identificacion;
    private String telefono;
    private String especialidad;
    private LocalDate fechaIngreso;
    private Double puntajePromedio;
    private Integer pcomision; // <-- NUEVO ATRIBUTO

    @ManyToOne
    @JoinColumn(name = "peluqueria_id")
    private Peluqueria peluqueria;
}