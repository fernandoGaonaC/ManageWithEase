package com.bcs.management.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

/**
 * Centraliza el tope de tamaño de página y la lista blanca de propiedades de
 * ordenamiento permitidas por cada listado.
 */
final class PaginacionSegura {

    static final int MAX_PAGE_SIZE = 50;

    private PaginacionSegura() {
    }

    static Pageable limitar(Pageable pageable) {
        if (pageable.isUnpaged() || pageable.getPageSize() <= MAX_PAGE_SIZE) {
            return pageable;
        }
        return PageRequest.of(pageable.getPageNumber(), MAX_PAGE_SIZE, pageable.getSort());
    }

    static Pageable limitarYOrdenar(Pageable pageable,
                                    Map<String, String> propiedadesPermitidas,
                                    Sort ordenDefecto) {
        Pageable limitado = limitar(pageable);
        if (limitado.isUnpaged()) {
            return limitado;
        }
        return PageRequest.of(limitado.getPageNumber(),
                limitado.getPageSize(),
                sanitizarOrden(limitado.getSort(), propiedadesPermitidas, ordenDefecto));
    }

    static Sort sanitizarOrden(Sort sort,
                               Map<String, String> propiedadesPermitidas,
                               Sort ordenDefecto) {
        List<Sort.Order> ordenes = new ArrayList<>();
        for (Sort.Order orden : sort) {
            String propiedad = propiedadesPermitidas.get(orden.getProperty());
            if (propiedad != null) {
                ordenes.add(new Sort.Order(orden.getDirection(), propiedad));
            }
        }
        return ordenes.isEmpty() ? ordenDefecto : Sort.by(ordenes);
    }
}
