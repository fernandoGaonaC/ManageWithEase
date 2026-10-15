package com.bcs.management.DTO;

import java.time.LocalDate;

import lombok.Getter;
import lombok.Setter;

@Setter @Getter 
public class SoporteDTO {
    private long id_soporte;
    private LocalDate fecha_inicio;
    private LocalDate fecha_fin;
    private String id_talento;
}
