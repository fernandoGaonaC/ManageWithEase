package com.bcs.management.Entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity 
@Table(name = "tribu")
@Getter @Setter
public class Tribu {
    @Id 
    private long id_tribu;
    private String nombre;
}
