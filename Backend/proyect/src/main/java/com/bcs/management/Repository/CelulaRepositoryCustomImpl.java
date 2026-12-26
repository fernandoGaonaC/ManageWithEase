package com.bcs.management.Repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.bcs.management.DTO.Celula.CelulaFiltro;
import com.bcs.management.DTO.Celula.CelulaResponse;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;

/**
 * Consultas nativas del listado de células con filtros server-side.
 *
 * <p>La búsqueda de texto usa {@code fn_normalizar_texto} (mayúsculas y tildes)
 * sobre el nombre de la célula, la tribu y el líder. El ordenamiento se resuelve
 * con una lista blanca para evitar cualquier inyección por el parámetro
 * {@code sort} y se conserva el orden por {@code id_celula} como desempate.</p>
 */
public class CelulaRepositoryCustomImpl implements CelulaRepositoryCustom {

    private static final Map<String, String> ORDEN_PERMITIDO = Map.of(
            "id_celula", "c.id_celula",
            "nombre", "c.nombre",
            "talento_requerido", "c.talento_requerido",
            "TalentoRequerido", "c.talento_requerido",
            "id_lider", "c.id_lider",
            "id_tribu", "c.id_tribu",
            "tribu", "t.nombre",
            "lider", "l.nombre");

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Page<CelulaResponse> findAllPaginado(Pageable pageable, CelulaFiltro filtro) {
        FiltroSql filtroSql = construirFiltro(filtro);

        String select = """
                SELECT c.id_celula, c.nombre, c.id_lider, c.id_tribu, c.talento_requerido
                FROM celula c
                JOIN tribu t ON t.id_tribu = c.id_tribu AND t.activo = true
                LEFT JOIN talentos l ON l.id = c.id_lider AND l.activo = true
                WHERE c.activo = true
                """ + filtroSql.condiciones()
                + " ORDER BY " + construirOrden(pageable.getSort());

        Query consulta = entityManager.createNativeQuery(select);
        aplicarParametros(consulta, filtroSql.parametros());
        consulta.setFirstResult((int) pageable.getOffset());
        consulta.setMaxResults(pageable.getPageSize());

        @SuppressWarnings("unchecked")
        List<Object[]> filas = consulta.getResultList();
        List<CelulaResponse> contenido = filas.stream().map(this::mapearFila).toList();

        String count = """
                SELECT COUNT(*)
                FROM celula c
                JOIN tribu t ON t.id_tribu = c.id_tribu AND t.activo = true
                LEFT JOIN talentos l ON l.id = c.id_lider AND l.activo = true
                WHERE c.activo = true
                """ + filtroSql.condiciones();

        Query consultaConteo = entityManager.createNativeQuery(count);
        aplicarParametros(consultaConteo, filtroSql.parametros());
        long total = ((Number) consultaConteo.getSingleResult()).longValue();

        return new PageImpl<>(contenido, pageable, total);
    }

    private FiltroSql construirFiltro(CelulaFiltro filtro) {
        StringBuilder condiciones = new StringBuilder();
        Map<String, Object> parametros = new HashMap<>();

        if (tieneTexto(filtro.q())) {
            condiciones.append("\n  AND strpos(public.fn_normalizar_texto(")
                    .append("concat_ws(' ', c.nombre, t.nombre, t.codigo, l.nombre, l.usuario)")
                    .append("), public.fn_normalizar_texto(CAST(:q AS text))) > 0");
            parametros.put("q", filtro.q().trim());
        }
        if (filtro.tribu() != null) {
            condiciones.append("\n  AND c.id_tribu = :tribu");
            parametros.put("tribu", filtro.tribu());
        }
        if (filtro.lider() != null) {
            condiciones.append("\n  AND c.id_lider = :lider");
            parametros.put("lider", filtro.lider());
        }
        if (filtro.talentoRequeridoMin() != null) {
            condiciones.append("\n  AND c.talento_requerido >= :talentoRequeridoMin");
            parametros.put("talentoRequeridoMin", filtro.talentoRequeridoMin());
        }
        if (filtro.talentoRequeridoMax() != null) {
            condiciones.append("\n  AND c.talento_requerido <= :talentoRequeridoMax");
            parametros.put("talentoRequeridoMax", filtro.talentoRequeridoMax());
        }

        return new FiltroSql(condiciones.toString(), parametros);
    }

    private boolean tieneTexto(String valor) {
        return valor != null && !valor.isBlank();
    }

    private String construirOrden(Sort sort) {
        List<String> ordenes = new ArrayList<>();
        boolean incluyeId = false;
        for (Sort.Order orden : sort) {
            String columna = ORDEN_PERMITIDO.get(orden.getProperty());
            if (columna == null) {
                continue;
            }
            ordenes.add(columna + (orden.isDescending() ? " DESC" : " ASC"));
            if ("c.id_celula".equals(columna)) {
                incluyeId = true;
            }
        }
        if (ordenes.isEmpty()) {
            return "c.id_celula ASC";
        }
        if (!incluyeId) {
            ordenes.add("c.id_celula ASC");
        }
        return String.join(", ", ordenes);
    }

    private void aplicarParametros(Query query, Map<String, Object> parametros) {
        for (Map.Entry<String, Object> entrada : parametros.entrySet()) {
            query.setParameter(entrada.getKey(), entrada.getValue());
        }
    }

    private CelulaResponse mapearFila(Object[] fila) {
        return new CelulaResponse(
                ((Number) fila[0]).longValue(),
                (String) fila[1],
                fila[2] != null ? ((Number) fila[2]).longValue() : null,
                ((Number) fila[3]).longValue(),
                ((Number) fila[4]).intValue());
    }

    private record FiltroSql(String condiciones,
                             Map<String, Object> parametros) {
    }
}
