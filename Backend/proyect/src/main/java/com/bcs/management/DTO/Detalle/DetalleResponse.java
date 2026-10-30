package com.bcs.management.DTO.Detalle;

public record DetalleResponse(
    Long id,
    Long id_planview,
    Long id_talento,
    double porcentaje_participacion,
    double carga_real
) {

}
