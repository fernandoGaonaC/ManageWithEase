package com.bcs.management.Entity;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "Iniciativa")
@Getter @Setter
@SQLDelete(sql = "UPDATE iniciativa SET activo = false WHERE id = ?")
@SQLRestriction("activo = true")
public class Iniciativa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    private long planview;

    private String nombre;

    private String estado;

    private double personas;

    private int capacidad;

    private Double porcentaje_proyecto;

    private String descripcion;

    private String seguimiento;

    private LocalDate fecha_inicio;

    private LocalDate fecha_fin;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_celula", nullable = false)
    private Celula celula;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_talento", nullable = false)
    private Talento talento;

    @Column(nullable = false)
    private Boolean activo = true;

    @OneToMany(mappedBy = "iniciativa", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetalleIniciativa> detalles = new ArrayList<>();
}
