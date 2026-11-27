package com.bcs.management.DTO.Kpi;

/**
 * Resumen de ocupación del talento agrupado por empresa.
 * La clasificación por rangos y el promedio se calculan en el backend para que
 * el frontend solo tenga que renderizar el resultado.
 */
public record OcupacionEmpresaResponse(
        String empresa,
        long totalTalentos,
        double ocupacionPromedio,
        long disponibles,
        long optimos,
        long sobrecargados
) {
}
