package com.bcs.management.DTO;

import java.time.LocalDate;


public record IniciativaDTO(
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
        String id_talento,
        Long id_celula
) {}
