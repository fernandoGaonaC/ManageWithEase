package com.bcs.management.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.bcs.management.Entity.Talento;

public interface TalentoRepository extends JpaRepository<Talento, Long> {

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
}
