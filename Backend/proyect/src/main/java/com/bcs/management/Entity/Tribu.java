package com.bcs.management.Entity;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity 
@Table(name = "tribu")
@Getter @Setter
public class Tribu {
    @Id 
    private long id_tribu;
    private String nombre;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_lider")
    private Talento lider;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_estratega")
    private Talento estratega;
    
}
