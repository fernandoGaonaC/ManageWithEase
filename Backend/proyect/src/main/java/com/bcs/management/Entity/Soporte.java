package com.bcs.management.Entity;
import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
@Entity
@Table(name = "Soporte")
@Getter @Setter
public class Soporte {
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id_soporte;
    
    private LocalDate fecha_inicio;
    
    private LocalDate fecha_fin;
    
    @ManyToOne (fetch = FetchType.LAZY)
    @JoinColumn (name = "id_talento", nullable = false)
    private Talento talento;
}
