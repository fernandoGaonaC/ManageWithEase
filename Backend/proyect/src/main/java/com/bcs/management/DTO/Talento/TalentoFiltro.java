package com.bcs.management.DTO.Talento;

/**
 * Criterios de búsqueda server-side del listado de talentos.
 * Los filtros distintos se combinan con AND.
 */
public record TalentoFiltro(
        String q,
        String empresa,
        String cargo,
        String rol,
        Double ocupacionMin,
        Double ocupacionMax) {

    public static TalentoFiltro vacio() {
        return new TalentoFiltro(null, null, null, null, null, null);
    }
}
