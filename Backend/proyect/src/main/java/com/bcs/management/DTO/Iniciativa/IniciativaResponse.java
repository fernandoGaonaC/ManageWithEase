package com.bcs.management.DTO.Iniciativa;

import java.time.LocalDate;

public record IniciativaResponse(
    Long id,
    long id_planview,
    String nombre,
    String estado,
    double personas,
    int capacidad,
    Double porcentaje_proyecto,
    String descripcion,
    String seguimiento,
    LocalDate fecha_inicio,
    LocalDate fecha_fin,
    Long id_talento,
    Long id_celula
) {

}
