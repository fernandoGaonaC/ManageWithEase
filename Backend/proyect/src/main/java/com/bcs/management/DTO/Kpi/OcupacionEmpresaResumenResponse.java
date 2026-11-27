package com.bcs.management.DTO.Kpi;

import java.util.List;

/**
 * Respuesta del endpoint de ocupación por empresa: incluye el promedio general
 * (ponderado por talento) y el detalle por empresa, ordenado alfabéticamente.
 */
public record OcupacionEmpresaResumenResponse(
        double promedioGeneral,
        List<OcupacionEmpresaResponse> empresas
) {
}
