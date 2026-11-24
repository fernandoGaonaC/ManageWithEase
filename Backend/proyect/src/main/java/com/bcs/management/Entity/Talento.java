package com.bcs.management.Entity;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "talentos",
       uniqueConstraints = @UniqueConstraint(name = "ux_talentos_usuario", columnNames = "usuario"))
@Getter @Setter
@SQLDelete(sql = "UPDATE talentos SET activo = false, deleted_at = CURRENT_TIMESTAMP WHERE id = ?")
@SQLRestriction("activo = true")
public class Talento {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    private String empresa;

    @Column(nullable = false)
    private String usuario;

    private String celular;

    private Double ocupacion;

    private String cargo;

    private String rol;

    @Column(nullable = false)
    private Boolean activo = true;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    @OneToMany(mappedBy = "talento", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetalleIniciativa> detallesIniciativa = new ArrayList<>();

    @OneToMany(mappedBy = "talento", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TalentoEspecialidad> especialidades = new ArrayList<>();

    @OneToMany(mappedBy = "talento", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TalentoCelula> celulas = new ArrayList<>();

    @OneToMany(mappedBy = "id_Estratega", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CelulaEstrategas> estrategias = new ArrayList<>();

    @OneToMany(mappedBy = "id_estratega", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TribuFacilitadores> facilitaciones = new ArrayList<>();
}
