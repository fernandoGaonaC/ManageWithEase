package com.bcs.management.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bcs.management.Entity.CatalogoOpcion;
import com.bcs.management.Entity.TipoCatalogo;

@Repository
public interface CatalogoOpcionRepository extends JpaRepository<CatalogoOpcion, Long> {

    List<CatalogoOpcion> findByTipoOrderByOrdenAscValorAsc(TipoCatalogo tipo);

    boolean existsByTipo(TipoCatalogo tipo);

    boolean existsByTipoAndValorIgnoreCase(TipoCatalogo tipo, String valor);

    boolean existsByTipoAndValorIgnoreCaseAndIdNot(TipoCatalogo tipo, String valor, Long id);

    @Query("SELECT COALESCE(MAX(c.orden), -1) FROM CatalogoOpcion c WHERE c.tipo = :tipo")
    int maxOrden(@Param("tipo") TipoCatalogo tipo);
}
