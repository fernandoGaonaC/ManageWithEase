package com.bcs.management.Repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bcs.management.Entity.Iniciativa;

@Repository
public interface IniciativaRepository extends JpaRepository<Iniciativa, Long> {

    Optional<Iniciativa> findByPlanview(long planview);

    boolean existsByPlanview(long planview);

    @Query("SELECT COUNT(i) FROM Iniciativa i WHERE i.celula.id_celula = :idCelula")
    long contarPorCelula(@Param("idCelula") long idCelula);

    @Query("SELECT COUNT(i) FROM Iniciativa i WHERE i.talento.id = :idTalento")
    long contarPorTalento(@Param("idTalento") long idTalento);
}
