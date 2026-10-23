package com.bcs.management.DTO;


public record DetalleIniciativaDTO(
        Long id,
        long id_planview,
        String usuario,
        double porcentaje_participacion,
        double carga_real
) {}
