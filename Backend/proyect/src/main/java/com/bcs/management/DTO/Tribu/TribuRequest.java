package com.bcs.management.DTO.Tribu;

import com.bcs.management.Entity.Tribu;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TribuRequest(
    @NotBlank(message = "Debe tener un nombre válido")
    @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
    String nombre,
    Long id_lider,
    @NotBlank(message = "El código de la tribu es obligatorio")
    @Size(max = 10, message = "El código no puede superar los 10 caracteres")
    String Codigo
) {

    
    public Tribu toEntity() {
        Tribu tribu = new Tribu();
        tribu.setNombre(nombre);
        tribu.setCodigo(Codigo);
        return tribu;
    }
}
