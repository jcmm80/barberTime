package com.BarberTime.BarberTime.entity;


import jakarta.persistence.*;
import lombok.*;
import java.time.LocalTime;
import java.util.List;

@Entity
@Table(name = "peluquerias")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Peluqueria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // Añadido para PK, aunque el diagrama dice 'nombre', es buena práctica tener ID

    private String nombre;
    private Double latitud;
    private Double longitud;
    private java.time.LocalDate fechaApertura;
    private Double puntajePromedio;
    private String razonSocial;
    private String telefono;
    private String correo;
    private String ciudad;
    private String barrio;

    private LocalTime horarioApertura;
    private LocalTime horarioCierre;

    private Integer cantidadCubiculos;
    private String estado;

    // Relaciones OneToMany (Lado inverso)
    @OneToMany(mappedBy = "peluqueria", cascade = CascadeType.ALL)
    private List<Peluquero> peluqueros;

    @OneToMany(mappedBy = "peluqueria", cascade = CascadeType.ALL)
    private List<Administrador> administradores;

    @OneToMany(mappedBy = "peluqueria", cascade = CascadeType.ALL)
    private List<Cubiculo> cubiculos;

    @OneToMany(mappedBy = "peluqueria", cascade = CascadeType.ALL)
    private List<Servicio> servicios;

    @OneToMany(mappedBy = "peluqueria", cascade = CascadeType.ALL)
    private List<Licencia> licencias;
}