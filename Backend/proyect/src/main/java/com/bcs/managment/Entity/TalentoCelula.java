package com.bcs.managment.Entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity 
@Table(name = "talento_celula")
@Getter @Setter 
public class TalentoCelula {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // <-- Llave primaria simple y automática

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_celula", nullable = false) // Reemplaza a MapsId
    private Celula celula;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario", nullable = false)   // Reemplaza a MapsId
    private Talento talento;
    
}
