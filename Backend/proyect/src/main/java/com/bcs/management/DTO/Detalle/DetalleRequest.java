package com.bcs.management.DTO.Detalle;

import com.bcs.management.Entity.DetalleIniciativa;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

public record DetalleRequest(
    /* ID Planview de la iniciativa a la que se asigna el talento. */
    @NotNull(message = "El ID Planview de la iniciativa es obligatorio")
    Long id_planview,

    /* ID del talento asignado. */
    @NotNull(message = "El ID del talento es obligatorio")
    Long id_talento,

    @DecimalMin(value = "0.0", message = "El porcentaje de participación no puede ser negativo")
    double porcentaje_participacion
) {

    /* Mapea los campos simples. La iniciativa y el talento los resuelve el servicio. */
    public DetalleIniciativa toEntity() {
        DetalleIniciativa detalle = new DetalleIniciativa();
        detalle.setPorcentaje_participacion(porcentaje_participacion);
        return detalle;
    }
}
