package com.BarberTime.BarberTime.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "clientes")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Cliente extends Usuario{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private String apellido;

    @Column(nullable = false, unique = true)
    private String identificacion;

    @Column(nullable = false)
    private LocalDate fechaNacimiento;

    private String email;
    private String telefono;

    // Coordenadas del mapa
    private Double latitud;
    private Double longitud;

    private String direccion;
    private String tipoCabello;

}