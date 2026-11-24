package com.bcs.management.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bcs.management.Entity.Tribu;

@Repository
public interface TribuRepository extends JpaRepository<Tribu, Long> {

    /*
     * Consultas nativas para validar también contra tribus inactivas: el unique
     * de la base de datos considera todas las filas, no solo las activas.
     */
    @Query(value = "SELECT EXISTS (SELECT 1 FROM tribu WHERE codigo = :codigo)", nativeQuery = true)
    boolean existsByCodigo(@Param("codigo") String codigo);

    @Query(value = "SELECT EXISTS (SELECT 1 FROM tribu WHERE codigo = :codigo AND id_tribu <> :id)", nativeQuery = true)
    boolean existsByCodigoEnOtraTribu(@Param("codigo") String codigo, @Param("id") Long id);

    @Query("SELECT COUNT(t) FROM Tribu t WHERE t.lider.id = :idTalento")
    long contarPorLider(@Param("idTalento") Long idTalento);
}
