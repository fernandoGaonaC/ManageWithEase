package com.bcs.management.DTO;

import java.time.LocalDate;

import lombok.Getter;
import lombok.Setter;

@Setter @Getter 
public class IniciativaDTO {
    private long id_planview;
    private String nombre;
    private String estado;
    private double personas;
    private int capacidad;
    private Double porcentaje_proyecto;
    private String descripcion;
    private String seguimiento;
    private LocalDate fecha_inicio;
    private LocalDate fecha_fin;
    private String id_talento;
    private Long id_celula;
    
}
