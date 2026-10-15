package com.bcs.management.DTO;

import lombok.Getter;
import lombok.Setter;

@Getter @Setter 
public class DetalleIniciativaDTO {
    private Long id;
    private long id_planview;
    private String usuario;
    private double porcentaje_participacion;
    private double porcentaje_proyecto;
    private double carga_real;
    private double ocupacion;
}
