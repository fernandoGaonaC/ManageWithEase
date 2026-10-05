package com.bcs.managment.Entity;

import java.time.LocalDateTime;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType; 
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;  
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "Iniciativa")
@Getter @Setter
public class Iniciativa {
    
    @Id 
    private long id_planview;
    private String nombre;
    private String estado;
    private double personas;
    private int capacidad;
    private String descripcion;
    private String seguimiento;
    private LocalDateTime fecha_inicio;
    private LocalDateTime fecha_fin;
    
    @ManyToOne(fetch = FetchType.LAZY) 
    @JoinColumn(name = "id_celula", nullable = false)
    private Celula celula;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_talento", nullable = false)
    private Talento talento;

   
}
