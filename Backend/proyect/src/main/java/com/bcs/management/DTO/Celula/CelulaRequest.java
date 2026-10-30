package com.bcs.management.DTO.Celula;

import com.bcs.management.Entity.Celula;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record CelulaRequest(
    @NotBlank(message = "El nombre de la célula es obligatorio")
    @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
    String nombre,

    /* Usuario del talento que lidera la célula. */
    @NotNull(message = "El ID del líder es obligatorio")
    Long id_lider,

    @NotNull(message = "El ID de la tribu es obligatorio")
    Long id_tribu,

    @PositiveOrZero(message = "El número de talentos requeridos no puede ser negativo")
    int talento_requerido
) {

    /* Mapea los campos simples. El líder y la tribu los resuelve el servicio. */
    public Celula toEntity() {
        Celula celula = new Celula();
        celula.setNombre(nombre);
        celula.setTalentoRequerido(talento_requerido);
        return celula;
    }
}
