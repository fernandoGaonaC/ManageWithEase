package com.bcs.management.Entity;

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
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "talentos")
@Getter @Setter
@SQLDelete(sql = "UPDATE talentos SET activo = false WHERE id = ?")
@SQLRestriction("activo = true")
public class Talento {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;

    private String empresa;

    @Column(unique = true)
    private String usuario;

    private String celular;

    private Double ocupacion;

    private String cargo;

    private String rol;

    @Column(nullable = false)
    private Boolean activo = true;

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
