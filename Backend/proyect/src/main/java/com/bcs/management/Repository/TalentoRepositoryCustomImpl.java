package com.bcs.management.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.bcs.management.DTO.Talento.TalentoFiltro;
import com.bcs.management.DTO.Talento.TalentoResponse;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;

/**
 * Consultas nativas del listado de talentos con filtros server-side.
 *
 * <p>La normalización de texto (mayúsculas y tildes) y la ocupación usan las
 * funciones SQL versionadas por Flyway. La fecha de referencia se parametriza
 * desde Java y el ordenamiento se resuelve con una lista blanca para evitar
 * cualquier inyección por el parámetro {@code sort}.</p>
 */
public class TalentoRepositoryCustomImpl implements TalentoRepositoryCustom {

    private static final Map<String, String> ORDEN_PERMITIDO = Map.of(
            "id", "b.id",
            "usuario", "b.usuario",
            "nombre", "b.nombre",
            "empresa", "b.empresa",
            "celular", "b.celular",
            "cargo", "b.cargo",
            "rol", "b.rol");

    private static final String TEXTO_BUSQUEDA =
            "concat_ws(' ', t.usuario, t.nombre, t.empresa, t.cargo, t.rol, t.celular)";

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Page<TalentoResponse> buscarPaginado(TalentoFiltro filtro,
                                                LocalDate hoy,
                                                Pageable pageable) {
        FiltroSql filtroSql = construirFiltro(filtro);
        Map<String, Object> parametros = new HashMap<>(filtroSql.parametros());
        parametros.put("hoy", hoy);

        String select = """
                SELECT b.id, b.usuario, b.nombre, b.empresa, b.celular, b.cargo, b.rol, b.ocupacion
                FROM (
                    SELECT t.id, t.usuario, t.nombre, t.empresa, t.celular, t.cargo, t.rol,
                           public.fn_ocupacion_talento(t.id, CAST(:hoy AS date)) AS ocupacion
                    FROM talentos t
                    WHERE t.activo = true
                """ + filtroSql.condiciones() + """
                ) b
                WHERE 1 = 1
                """ + filtroSql.condicionesRango()
                + " ORDER BY " + construirOrden(pageable.getSort());

        Query consulta = entityManager.createNativeQuery(select);
        aplicarParametros(consulta, parametros);
        consulta.setFirstResult((int) pageable.getOffset());
        consulta.setMaxResults(pageable.getPageSize());

        @SuppressWarnings("unchecked")
        List<Object[]> filas = consulta.getResultList();
        List<TalentoResponse> contenido = filas.stream().map(this::mapearFila).toList();

        String count = """
                SELECT COUNT(*)
                FROM (
                    SELECT t.id,
                           public.fn_ocupacion_talento(t.id, CAST(:hoy AS date)) AS ocupacion
                    FROM talentos t
                    WHERE t.activo = true
                """ + filtroSql.condiciones() + """
                ) b
                WHERE 1 = 1
                """ + filtroSql.condicionesRango();

        Query consultaConteo = entityManager.createNativeQuery(count);
        aplicarParametros(consultaConteo, parametros);
        long total = ((Number) consultaConteo.getSingleResult()).longValue();

        return new PageImpl<>(contenido, pageable, total);
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<String> listarEmpresas() {
        Query consulta = entityManager.createNativeQuery("""
                SELECT btrim(t.empresa) AS empresa
                FROM talentos t
                WHERE t.activo = true
                  AND t.empresa IS NOT NULL
                  AND btrim(t.empresa) <> ''
                GROUP BY btrim(t.empresa)
                ORDER BY lower(btrim(t.empresa)), btrim(t.empresa)
                """);
        return consulta.getResultList();
    }

    private FiltroSql construirFiltro(TalentoFiltro filtro) {
        StringBuilder condiciones = new StringBuilder();
        StringBuilder condicionesRango = new StringBuilder();
        Map<String, Object> parametros = new HashMap<>();

        if (tieneTexto(filtro.q())) {
            condiciones.append("\n  AND strpos(public.fn_normalizar_texto(")
                    .append(TEXTO_BUSQUEDA)
                    .append("), public.fn_normalizar_texto(CAST(:q AS text))) > 0");
            parametros.put("q", filtro.q().trim());
        }
        agregarIgualdadNormalizada(condiciones, parametros, "empresa", "t.empresa", filtro.empresa());
        agregarIgualdadNormalizada(condiciones, parametros, "cargo", "t.cargo", filtro.cargo());
        agregarIgualdadNormalizada(condiciones, parametros, "rol", "t.rol", filtro.rol());

        if (filtro.ocupacionMin() != null) {
            condicionesRango.append(
                    "\n  AND round(CAST(b.ocupacion AS numeric), 2) >= CAST(:ocupacionMin AS numeric)");
            parametros.put("ocupacionMin", BigDecimal.valueOf(filtro.ocupacionMin()));
        }
        if (filtro.ocupacionMax() != null) {
            condicionesRango.append(
                    "\n  AND round(CAST(b.ocupacion AS numeric), 2) <= CAST(:ocupacionMax AS numeric)");
            parametros.put("ocupacionMax", BigDecimal.valueOf(filtro.ocupacionMax()));
        }

        return new FiltroSql(condiciones.toString(), condicionesRango.toString(), parametros);
    }

    private void agregarIgualdadNormalizada(StringBuilder condiciones,
                                            Map<String, Object> parametros,
                                            String nombreParametro,
                                            String columna,
                                            String valor) {
        if (!tieneTexto(valor)) {
            return;
        }
        condiciones.append("\n  AND public.fn_normalizar_texto(btrim(")
                .append(columna)
                .append(")) = public.fn_normalizar_texto(CAST(:")
                .append(nombreParametro)
                .append(" AS text))");
        parametros.put(nombreParametro, valor.trim());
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
            if ("b.id".equals(columna)) {
                incluyeId = true;
            }
        }
        if (ordenes.isEmpty()) {
            return "b.id ASC";
        }
        if (!incluyeId) {
            ordenes.add("b.id ASC");
        }
        return String.join(", ", ordenes);
    }

    private void aplicarParametros(Query query, Map<String, Object> parametros) {
        for (Map.Entry<String, Object> entrada : parametros.entrySet()) {
            query.setParameter(entrada.getKey(), entrada.getValue());
        }
    }

    private TalentoResponse mapearFila(Object[] fila) {
        return new TalentoResponse(
                ((Number) fila[0]).longValue(),
                (String) fila[1],
                (String) fila[2],
                (String) fila[3],
                (String) fila[4],
                fila[7] != null ? ((Number) fila[7]).doubleValue() : 0.0,
                (String) fila[5],
                (String) fila[6]);
    }

    private record FiltroSql(String condiciones,
                             String condicionesRango,
                             Map<String, Object> parametros) {
    }
}
