package com.bcs.management.DTO.Iniciativa;

import java.util.List;

/**
 * Criterios de búsqueda server-side del listado de iniciativas.
 * Los filtros distintos se combinan con AND y los estados seleccionados con OR.
 */
public record IniciativaFiltro(
        String q,
        List<String> estados,
        Long celula,
        Long lider,
        Double avanceMin,
        Double avanceMax) {

    public static IniciativaFiltro vacio() {
        return new IniciativaFiltro(null, null, null, null, null, null);
    }
}
