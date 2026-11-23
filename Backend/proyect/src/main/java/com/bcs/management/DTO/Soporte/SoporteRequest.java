package com.bcs.management.DTO.Soporte;

import java.time.LocalDate;

import com.bcs.management.Entity.Soporte;

import jakarta.validation.constraints.NotNull;

public record SoporteRequest(
    @NotNull(message = "La fecha de inicio es obligatoria")
    LocalDate fecha_inicio,

    @NotNull(message = "La fecha de fin es obligatoria")
    LocalDate fecha_fin,

    /* ID del talento que recibe el soporte. */
    @NotNull(message = "El ID del talento es obligatorio")
    Long id_talento
) {

    /* Mapea los campos simples. El talento lo resuelve el servicio. */
    public Soporte toEntity() {
        Soporte soporte = new Soporte();
        soporte.setFecha_inicio(fecha_inicio);
        soporte.setFecha_fin(fecha_fin);
        return soporte;
    }
}
