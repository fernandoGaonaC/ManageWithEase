package com.bcs.management.Entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity 
@Table(name = "detalle_iniciativa")
@Getter @Setter 
public class DetalleIniciativa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "id_iniciativa", nullable = false) 
    private Iniciativa iniciativa;

    @ManyToOne
    @JoinColumn(name = "usuario", nullable = false)     
    private Talento talento;

    private double porcentaje_participacion;
    
    private double carga_real;
}
