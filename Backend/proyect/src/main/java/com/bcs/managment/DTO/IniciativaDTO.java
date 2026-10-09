package com.bcs.managment.DTO;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Setter @Getter 
public class IniciativaDTO {
    private long id_planview;
    private String nombre;
    private String estado;
    private double personas;
    private int capacidad;
    private String descripcion;
    private String seguimiento;
    private LocalDateTime fecha_inicio;
    private LocalDateTime fecha_fin;
    private String id_talento;
    private Long id_celula;
    
}
