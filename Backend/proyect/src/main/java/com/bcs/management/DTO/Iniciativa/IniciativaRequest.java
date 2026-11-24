package com.bcs.management.DTO.Iniciativa;

import java.time.LocalDate;

import com.bcs.management.Entity.Iniciativa;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record IniciativaRequest(
    /* ID Planview con el que se identifica la iniciativa. */
    @NotNull(message = "El ID Planview es obligatorio")
    Long id_planview,

    @NotBlank(message = "El nombre de la iniciativa es obligatorio")
    @Size(max = 150, message = "El nombre no puede superar los 150 caracteres")
    String nombre,

    @NotBlank(message = "El estado de la iniciativa es obligatorio")
    String estado,

    @PositiveOrZero(message = "El número de personas no puede ser negativo")
    double personas,

    @PositiveOrZero(message = "La capacidad no puede ser negativa")
    int capacidad,

    String descripcion,

    String seguimiento,

    @NotNull(message = "La fecha de inicio es obligatoria")
    LocalDate fecha_inicio,

    @NotNull(message = "La fecha de fin es obligatoria")
    LocalDate fecha_fin,

    /* ID del talento responsable de la iniciativa. */
    @NotNull(message = "El ID del talento responsable es obligatorio")
    Long id_talento,

    @NotNull(message = "El ID de la célula es obligatorio")
    Long id_celula
) {

    /* Mapea los campos simples. El talento y la célula los resuelve el servicio. */
    public Iniciativa toEntity() {
        Iniciativa iniciativa = new Iniciativa();
        iniciativa.setPlanview(id_planview);
        iniciativa.setNombre(nombre);
        iniciativa.setEstado(estado);
        iniciativa.setPersonas(personas);
        iniciativa.setCapacidad(capacidad);
        iniciativa.setDescripcion(descripcion);
        iniciativa.setSeguimiento(seguimiento);
        iniciativa.setFecha_inicio(fecha_inicio);
        iniciativa.setFecha_fin(fecha_fin);
        return iniciativa;
    }
}
