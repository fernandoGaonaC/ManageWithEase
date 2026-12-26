package com.bcs.management.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bcs.management.Entity.Celula;

@Repository
public interface CelulaRepository extends JpaRepository<Celula, Long>, CelulaRepositoryCustom {

    @Query("SELECT COUNT(c) FROM Celula c WHERE c.tribu.id_tribu = :idTribu")
    long contarPorTribu(@Param("idTribu") long idTribu);

    @Query("SELECT COUNT(c) FROM Celula c WHERE c.id_Lider.id = :idTalento")
    long contarPorLider(@Param("idTalento") Long idTalento);
}
