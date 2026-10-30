package com.bcs.management.DTO.Soporte;

import java.time.LocalDate;

public record SoporteResponse(
    Long id_soporte,
    LocalDate fecha_inicio,
    LocalDate fecha_fin,
    Long id_talento
) {

}
