package com.bcs.management.Entity;

import java.time.Instant;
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
@SQLDelete(sql = "UPDATE iniciativa SET activo = false, deleted_at = CURRENT_TIMESTAMP WHERE id = ?")
@SQLRestriction("activo = true")
public class Iniciativa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(nullable = false)
    private long planview;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private String estado;

    private double personas;

    private int capacidad;

    private Double porcentaje_proyecto;

    private String descripcion;

    private String seguimiento;

    @Column(nullable = false)
    private LocalDate fecha_inicio;

    @Column(nullable = false)
    private LocalDate fecha_fin;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_celula", nullable = false)
    private Celula celula;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_talento", nullable = false)
    private Talento talento;

    @Column(nullable = false)
    private Boolean activo = true;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    @OneToMany(mappedBy = "iniciativa", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetalleIniciativa> detalles = new ArrayList<>();
}
