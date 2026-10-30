package com.bcs.management.Entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity 
@Table(name = "talento_celula")
@Getter @Setter 
public class TalentoCelula {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; 

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_celula", nullable = false) 
    private Celula celula;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_talento", nullable = false)
    private Talento talento;
    
    private String RolCelula;
}
