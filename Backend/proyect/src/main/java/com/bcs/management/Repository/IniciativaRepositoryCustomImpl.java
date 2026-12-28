package com.bcs.management.Repository;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.bcs.management.DTO.Iniciativa.IniciativaFiltro;
import com.bcs.management.DTO.Iniciativa.IniciativaResponse;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;

/**
 * Consultas nativas del listado de iniciativas con filtros server-side.
 *
 * <p>La búsqueda de texto usa {@code fn_normalizar_texto} y el avance se calcula
 * con {@code fn_avance_iniciativa} usando la fecha de referencia parametrizada
 * desde Java. El estado mostrado replica la regla del servicio: si el avance es
 * del 100 % y el estado no es completado, se presenta como "Completada". El
 * ordenamiento se resuelve con una lista blanca para evitar inyección por
 * {@code sort}.</p>
 */
public class IniciativaRepositoryCustomImpl implements IniciativaRepositoryCustom {

    private static final Map<String, String> ORDEN_PERMITIDO = Map.ofEntries(
            Map.entry("id", "f.id"),
            Map.entry("planview", "f.planview"),
            Map.entry("id_planview", "f.planview"),
            Map.entry("nombre", "f.nombre"),
            Map.entry("estado", "f.estado_calc"),
            Map.entry("personas", "f.personas"),
            Map.entry("capacidad", "f.capacidad"),
            Map.entry("porcentaje_proyecto", "f.avance"),
            Map.entry("fecha_inicio", "f.fecha_inicio"),
            Map.entry("fecha_fin", "f.fecha_fin"),
            Map.entry("id_celula", "f.id_celula"),
            Map.entry("celula", "f.id_celula"),
            Map.entry("id_talento", "f.id_talento"),
            Map.entry("talento", "f.id_talento"),
            Map.entry("lider", "f.id_talento"));

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Page<IniciativaResponse> buscarPaginado(IniciativaFiltro filtro,
                                                   LocalDate hoy,
                                                   Pageable pageable) {
        FiltroSql filtroSql = construirFiltro(filtro);
        Map<String, Object> parametros = new HashMap<>(filtroSql.parametros());
        parametros.put("hoy", hoy);

        String base = """
                SELECT i.id, i.planview, i.nombre, i.estado, i.personas, i.capacidad,
                       i.descripcion, i.seguimiento, i.fecha_inicio, i.fecha_fin,
                       i.id_talento, i.id_celula,
                       public.fn_avance_iniciativa(
                           i.fecha_inicio, i.fecha_fin, CAST(:hoy AS date)
                       ) AS avance
                FROM iniciativa i
                JOIN celula c ON c.id_celula = i.id_celula AND c.activo = true
                JOIN talentos l ON l.id = i.id_talento AND l.activo = true
                WHERE i.activo = true
                """ + filtroSql.condicionesBase();

        String conEstado = """
                SELECT b.id, b.planview, b.nombre, b.estado, b.personas, b.capacidad,
                       b.descripcion, b.seguimiento, b.fecha_inicio, b.fecha_fin,
                       b.id_talento, b.id_celula, b.avance,
                       CASE
                           WHEN b.avance >= 1.0 AND NOT public.fn_es_completada(b.estado)
                           THEN 'Completada'
                           ELSE b.estado
                       END AS estado_calc
                FROM (""" + base + """
                ) b
                """;

        String select = """
                SELECT f.id, f.planview, f.nombre, f.estado_calc AS estado,
                       f.personas, f.capacidad, f.avance, f.descripcion, f.seguimiento,
                       f.fecha_inicio, f.fecha_fin, f.id_talento, f.id_celula
                FROM (""" + conEstado + """
                ) f
                WHERE 1 = 1
                """ + filtroSql.condicionesExternas()
                + " ORDER BY " + construirOrden(pageable.getSort());

        Query consulta = entityManager.createNativeQuery(select);
        aplicarParametros(consulta, parametros);
        consulta.setFirstResult((int) pageable.getOffset());
        consulta.setMaxResults(pageable.getPageSize());

        @SuppressWarnings("unchecked")
        List<Object[]> filas = consulta.getResultList();
        List<IniciativaResponse> contenido = filas.stream().map(this::mapearFila).toList();

        String count = """
                SELECT COUNT(*)
                FROM (""" + conEstado + """
                ) f
                WHERE 1 = 1
                """ + filtroSql.condicionesExternas();

        Query consultaConteo = entityManager.createNativeQuery(count);
        aplicarParametros(consultaConteo, parametros);
        long total = ((Number) consultaConteo.getSingleResult()).longValue();

        return new PageImpl<>(contenido, pageable, total);
    }

    private FiltroSql construirFiltro(IniciativaFiltro filtro) {
        StringBuilder condicionesBase = new StringBuilder();
        StringBuilder condicionesExternas = new StringBuilder();
        Map<String, Object> parametros = new HashMap<>();

        if (tieneTexto(filtro.q())) {
            condicionesBase.append("\n  AND strpos(public.fn_normalizar_texto(")
                    .append("concat_ws(' ', CAST(i.planview AS text), i.nombre, i.descripcion, ")
                    .append("i.seguimiento, c.nombre, l.nombre, l.usuario)")
                    .append("), public.fn_normalizar_texto(CAST(:q AS text))) > 0");
            parametros.put("q", filtro.q().trim());
        }
        if (filtro.celula() != null) {
            condicionesBase.append("\n  AND i.id_celula = :celula");
            parametros.put("celula", filtro.celula());
        }
        if (filtro.lider() != null) {
            condicionesBase.append("\n  AND i.id_talento = :lider");
            parametros.put("lider", filtro.lider());
        }

        if (filtro.estados() != null && !filtro.estados().isEmpty()) {
            List<String> partes = new ArrayList<>();
            for (int i = 0; i < filtro.estados().size(); i++) {
                String estado = filtro.estados().get(i);
                String nombreParametro = "estado" + i;
                String estadoNormalizado = normalizarEstado(estado);
                if (esSinonimoCompletada(estadoNormalizado)) {
                    partes.add("""
                            public.fn_normalizar_texto(btrim(f.estado_calc)) IN (
                                'completada', 'completado', 'finalizada'
                            )""");
                } else {
                    partes.add("public.fn_normalizar_texto(btrim(f.estado_calc)) = "
                            + "public.fn_normalizar_texto(CAST(:" + nombreParametro + " AS text))");
                    parametros.put(nombreParametro, estado.trim());
                }
            }
            if (!partes.isEmpty()) {
                condicionesExternas.append("\n  AND (")
                        .append(String.join(" OR ", partes))
                        .append(")");
            }
        }

        if (filtro.avanceMin() != null) {
            condicionesExternas.append(
                    "\n  AND round(CAST(f.avance AS numeric) * 100, 2) >= CAST(:avanceMin AS numeric)");
            parametros.put("avanceMin", BigDecimal.valueOf(filtro.avanceMin()));
        }
        if (filtro.avanceMax() != null) {
            condicionesExternas.append(
                    "\n  AND round(CAST(f.avance AS numeric) * 100, 2) <= CAST(:avanceMax AS numeric)");
            parametros.put("avanceMax", BigDecimal.valueOf(filtro.avanceMax()));
        }

        return new FiltroSql(condicionesBase.toString(), condicionesExternas.toString(), parametros);
    }

    private String normalizarEstado(String estado) {
        return estado == null ? "" : estado.trim().toLowerCase();
    }

    private boolean esSinonimoCompletada(String estadoNormalizado) {
        return "completada".equals(estadoNormalizado)
                || "completado".equals(estadoNormalizado)
                || "finalizada".equals(estadoNormalizado);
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
            if ("f.id".equals(columna)) {
                incluyeId = true;
            }
        }
        if (ordenes.isEmpty()) {
            return "f.id ASC";
        }
        if (!incluyeId) {
            ordenes.add("f.id ASC");
        }
        return String.join(", ", ordenes);
    }

    private void aplicarParametros(Query query, Map<String, Object> parametros) {
        for (Map.Entry<String, Object> entrada : parametros.entrySet()) {
            query.setParameter(entrada.getKey(), entrada.getValue());
        }
    }

    private IniciativaResponse mapearFila(Object[] fila) {
        return new IniciativaResponse(
                ((Number) fila[0]).longValue(),
                ((Number) fila[1]).longValue(),
                (String) fila[2],
                (String) fila[3],
                ((Number) fila[4]).doubleValue(),
                ((Number) fila[5]).intValue(),
                fila[6] != null ? ((Number) fila[6]).doubleValue() : null,
                (String) fila[7],
                (String) fila[8],
                aLocalDate(fila[9]),
                aLocalDate(fila[10]),
                fila[11] != null ? ((Number) fila[11]).longValue() : null,
                fila[12] != null ? ((Number) fila[12]).longValue() : null);
    }

    private LocalDate aLocalDate(Object valor) {
        if (valor == null) {
            return null;
        }
        if (valor instanceof LocalDate localDate) {
            return localDate;
        }
        if (valor instanceof Date fecha) {
            return fecha.toLocalDate();
        }
        if (valor instanceof Timestamp timestamp) {
            return timestamp.toLocalDateTime().toLocalDate();
        }
        throw new IllegalStateException("Tipo de fecha no soportado: " + valor.getClass().getName());
    }

    private record FiltroSql(String condicionesBase,
                             String condicionesExternas,
                             Map<String, Object> parametros) {
    }
}
