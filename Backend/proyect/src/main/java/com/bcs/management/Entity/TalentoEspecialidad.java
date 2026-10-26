package com.bcs.management.Entity;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
@Entity 
@Table(name = "TalentoEspecialidad")
@Getter @Setter 
public class TalentoEspecialidad {

@Id 
@GeneratedValue (strategy = GenerationType.IDENTITY)
private  Long id;

@ManyToOne
@JoinColumn(name="usuario",nullable = false)
private Talento talento;

@ManyToOne 
@JoinColumn(name="Especialidad",nullable = false)
private Especialidad especialidad;

}
