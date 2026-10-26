package com.bcs.management.Entity;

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
@Table(name = "celula")
@Getter @Setter
public class Celula {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) 
    private long id_celula;

    private String nombre;

    @ManyToOne(fetch = FetchType.LAZY) 
    @JoinColumn(name = "id_lider",nullable = false) 
    private Talento id_Lider;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_tribu", nullable = false)
    private Tribu tribu;

    private int TalentoRequerido;
}
