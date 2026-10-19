package com.bcs.management.Entity;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity 
@Table (name = "talentos")
@Getter @Setter
public class Talento {
    @Id 
    private String usuario;
    private String nombre;
    private String empresa;
    private String canal;
    private String celular;
    private Double ocupacion;



}
