package com.bcs.management.Entity;

import java.time.Instant;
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
@Table(name = "celula")
@Getter @Setter
@SQLDelete(sql = "UPDATE celula SET activo = false, deleted_at = CURRENT_TIMESTAMP WHERE id_celula = ?")
@SQLRestriction("activo = true")
public class Celula {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id_celula;

    @Column(nullable = false)
    private String nombre;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_lider", nullable = false)
    private Talento id_Lider;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_tribu", nullable = false)
    private Tribu tribu;

    private int TalentoRequerido;

    @Column(nullable = false)
    private Boolean activo = true;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    @OneToMany(mappedBy = "celula", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TalentoCelula> talentos = new ArrayList<>();

    @OneToMany(mappedBy = "id_celula", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CelulaEstrategas> estrategas = new ArrayList<>();
}
