package com.bcs.management.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bcs.management.Entity.Tribu;

@Repository
public interface TribuRepository extends JpaRepository<Tribu, Long> {

    /*
     * Consulta nativa para incluir también las tribus inactivas: si se usara JPQL,
     * @SQLRestriction filtraría las inactivas y se podría reutilizar un id existente.
     */
    @Query(value = "SELECT COALESCE(MAX(id_tribu), 0) FROM tribu", nativeQuery = true)
    long obtenerUltimoId();

    @Query("SELECT COUNT(t) FROM Tribu t WHERE t.lider.id = :idTalento")
    long contarPorLider(@Param("idTalento") Long idTalento);
}
