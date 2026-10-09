package com.bcs.managment.DTO;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Setter @Getter 
public class SoporteDTO {
    private long id_soporte;
    private LocalDateTime fecha_inicio;
    private LocalDateTime fecha_fin;
    private String id_talento;
}
