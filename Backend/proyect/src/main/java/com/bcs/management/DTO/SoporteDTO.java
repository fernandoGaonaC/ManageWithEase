package com.bcs.management.DTO;

import java.time.LocalDate;


public record SoporteDTO(
        LocalDate fecha_inicio,
        LocalDate fecha_fin,
        String id_talento
) {}
