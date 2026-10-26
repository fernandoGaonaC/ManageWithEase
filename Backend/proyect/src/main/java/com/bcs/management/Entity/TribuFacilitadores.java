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
@Table(name="TribuFacilitadores")
@Getter @Setter 
public class TribuFacilitadores {
    @Id
    @GeneratedValue(strategy =GenerationType.IDENTITY)
    private Long Id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_tribu", nullable = false) 
    private Tribu id_tribu;
    
    @ManyToOne(fetch =FetchType.LAZY) 
    @JoinColumn (name = "id_estratega",nullable = false)
    private Talento id_estratega;
}
