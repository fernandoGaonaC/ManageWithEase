package com.bcs.management.Repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.bcs.management.DTO.Talento.OcupacionTalentoProjection;
import com.bcs.management.Entity.Talento;

public interface TalentoRepository extends JpaRepository<Talento, Long>, TalentoRepositoryCustom {

    /*
     * Consulta nativa para validar también contra talentos inactivos, ya que el
     * constraint único de la base de datos considera todas las filas.
     */
    @Query(value = "SELECT EXISTS (SELECT 1 FROM talentos WHERE usuario = :usuario)", nativeQuery = true)
    boolean existsByUsuario(@Param("usuario") String usuario);

    /*
     * Para actualizaciones: ignora el propio talento, pero sigue considerando
     * los inactivos porque el unique de usuario es global.
     */
    @Query(value = "SELECT EXISTS (SELECT 1 FROM talentos WHERE usuario = :usuario AND id <> :id)",
           nativeQuery = true)
    boolean existsByUsuarioEnOtroTalento(@Param("usuario") String usuario, @Param("id") Long id);

    /*
     * Calcula la ocupación de todos los talentos indicados en una sola consulta
     * mediante la función SQL versionada; evita el N+1 del listado.
     */
    @Query(value = """
            SELECT t.id AS "idTalento",
                   public.fn_ocupacion_talento(t.id, CAST(:hoy AS date)) AS ocupacion
            FROM talentos t
            WHERE t.id IN (:ids)
            """, nativeQuery = true)
    List<OcupacionTalentoProjection> calcularOcupaciones(
            @Param("ids") Collection<Long> ids,
            @Param("hoy") LocalDate hoy);
}
