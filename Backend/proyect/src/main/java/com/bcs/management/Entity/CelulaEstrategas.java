package com.bcs.management.Entity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
@Entity
@Table(name = "CelulaEstrategas")
@Getter @Setter 
public class CelulaEstrategas {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_celula" ,nullable = false)     
    private Celula id_celula;

    @ManyToOne(fetch = FetchType.LAZY) 
    @JoinColumn(name = "id_estratega" ,nullable = false)     
    private Talento id_Estratega;
}
