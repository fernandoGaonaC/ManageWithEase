package com.bcs.management.DTO.Celula;

/**
 * Criterios de búsqueda server-side del listado de células.
 * Los filtros distintos se combinan con AND.
 */
public record CelulaFiltro(
        String q,
        Long tribu,
        Long lider,
        Integer talentoRequeridoMin,
        Integer talentoRequeridoMax) {

    public static CelulaFiltro vacio() {
        return new CelulaFiltro(null, null, null, null, null);
    }
}
