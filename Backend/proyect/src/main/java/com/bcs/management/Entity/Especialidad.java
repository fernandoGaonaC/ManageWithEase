package com.bcs.management.Entity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
@Entity
@Getter@Setter
@Table(name="Especialidad")
public class Especialidad {
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    
    private String Nombre;
    
    private String Area;

}
