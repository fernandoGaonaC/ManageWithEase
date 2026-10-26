package com.bcs.management.Entity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity 
@Table (name = "talentos")
@Getter @Setter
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

}
