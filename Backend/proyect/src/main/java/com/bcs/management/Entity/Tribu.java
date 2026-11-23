package com.bcs.management.Entity;

import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;      // <--- Nuevo import
import jakarta.persistence.GenerationType;      // <--- Nuevo import
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "tribu")
@Getter @Setter
@SQLDelete(sql = "UPDATE tribu SET activo = false WHERE id_tribu = ?")
@SQLRestriction("activo = true")
public class Tribu {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // <--- Agrega esta línea
    private Long id_tribu;

    private String nombre;

    private String Codigo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_lider")
    private Talento lider;

    @Column(nullable = false)
    private Boolean activo = true;

    @OneToMany(mappedBy = "id_tribu", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TribuFacilitadores> facilitadores = new ArrayList<>();
}
