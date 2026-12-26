package com.bcs.management.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.bcs.management.Entity.Celula;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Order;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Root;

/**
 * Paginado y ordenamiento de células mediante Criteria API.
 *
 * <p>Se evita {@code JpaSort.unsafe}: Spring Data interpreta el guion bajo de
 * {@code id_celula} como una ruta de propiedades y rompe el orden. Aquí se
 * traduce una lista blanca de propiedades de orden a rutas reales de la
 * entidad y se ignora cualquier propiedad no permitida.</p>
 */
public class CelulaRepositoryCustomImpl implements CelulaRepositoryCustom {

    private static final Map<String, String> ORDEN_PERMITIDO = Map.of(
            "id_celula", "id_celula",
            "nombre", "nombre",
            "talento_requerido", "TalentoRequerido",
            "TalentoRequerido", "TalentoRequerido",
            "id_lider", "id_Lider.id",
            "id_tribu", "tribu.id_tribu");

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Page<Celula> findAllPaginado(Pageable pageable) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();

        CriteriaQuery<Celula> consulta = cb.createQuery(Celula.class);
        Root<Celula> raiz = consulta.from(Celula.class);
        raiz.fetch("id_Lider", JoinType.LEFT);
        raiz.fetch("tribu", JoinType.INNER);
        consulta.select(raiz);
        consulta.where(cb.isTrue(raiz.get("activo")));
        consulta.orderBy(construirOrden(cb, raiz, pageable.getSort()));

        TypedQuery<Celula> query = entityManager.createQuery(consulta);
        query.setFirstResult((int) pageable.getOffset());
        query.setMaxResults(pageable.getPageSize());
        List<Celula> contenido = query.getResultList();

        CriteriaQuery<Long> consultaConteo = cb.createQuery(Long.class);
        Root<Celula> raizConteo = consultaConteo.from(Celula.class);
        consultaConteo.select(cb.count(raizConteo));
        consultaConteo.where(cb.isTrue(raizConteo.get("activo")));
        long total = entityManager.createQuery(consultaConteo).getSingleResult();

        return new PageImpl<>(contenido, pageable, total);
    }

    private List<Order> construirOrden(CriteriaBuilder cb,
                                       Root<Celula> raiz,
                                       Sort sort) {
        List<Order> ordenes = new ArrayList<>();
        for (Sort.Order orden : sort) {
            String propiedad = ORDEN_PERMITIDO.get(orden.getProperty());
            if (propiedad == null) {
                continue;
            }
            Path<Object> ruta = resolverRuta(raiz, propiedad);
            ordenes.add(orden.isDescending() ? cb.desc(ruta) : cb.asc(ruta));
        }
        if (ordenes.isEmpty()) {
            ordenes.add(cb.asc(raiz.get("id_celula")));
        }
        return ordenes;
    }

    private Path<Object> resolverRuta(Root<Celula> raiz, String propiedad) {
        Path<Object> ruta = null;
        for (String parte : propiedad.split("\\.")) {
            ruta = ruta == null ? raiz.get(parte) : ruta.get(parte);
        }
        return ruta;
    }
}
