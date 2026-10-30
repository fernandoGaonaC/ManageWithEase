package com.bcs.management.DTO.Tribu;

import com.bcs.management.Entity.Tribu;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TribuRequest(
    @NotBlank(message = "Debe tener un nombre válido")
    @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
    String nombre,

    /* ID del talento que lidera la tribu. */
    Long id_lider
) {

    /* Mapea los campos simples. El líder lo resuelve el servicio. */
    public Tribu toEntity() {
        Tribu tribu = new Tribu();
        tribu.setNombre(nombre);
        return tribu;
    }
}
