package com.bcs.management.DTO;

/**
 * Proyección con el número de talentos asignados a cada célula.
 * Se usa para el gráfico estadístico del frontend, por eso conserva camelCase.
 */
public record CelulaConteoDTO(
    long idCelula,
    String nombreCelula,
    long totalTalentos
) {

}
