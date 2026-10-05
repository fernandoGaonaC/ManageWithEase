package com.bcs.managment.Entity;
import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
@Entity
@Table(name = "Soporte")
@Getter @Setter
public class Soporte {
    @Id 
    private long id_soporte;
    private LocalDateTime fecha_inicio;
    private LocalDateTime fecha_fin;
    @ManyToOne (fetch = FetchType.LAZY)
    @JoinColumn (name = "id_talento", nullable = false)
    private Talento talento;
}
