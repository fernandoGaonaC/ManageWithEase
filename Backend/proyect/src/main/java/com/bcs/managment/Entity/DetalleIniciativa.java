package com.bcs.managment.Entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity 
@Table(name = "detalle_iniciativa")
@Getter @Setter 
public class DetalleIniciativa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // <-- Llave primaria simple y automática

    @ManyToOne
    @JoinColumn(name = "id_planview", nullable = false) // Reemplaza a MapsId
    private Iniciativa iniciativa;

    @ManyToOne
    @JoinColumn(name = "usuario", nullable = false)     // Reemplaza a MapsId
    private Talento talento;

    private double porcentaje_participacion;
    private double porcentaje_proyecto;
    private double carga_real;
    private double ocupacion;
}
