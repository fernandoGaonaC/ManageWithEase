package com.bcs.management.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bcs.management.DTO.CelulaConteoDTO;
import com.bcs.management.Entity.TalentoCelula;

@Repository
public interface TalentoCelulaRepository extends JpaRepository<TalentoCelula, Long> {

    @Query("SELECT new com.bcs.management.DTO.CelulaConteoDTO(t.celula.id_celula, t.celula.nombre, COUNT(t)) " +
           "FROM TalentoCelula t " +
           "GROUP BY t.celula.id_celula, t.celula.nombre")
    List<CelulaConteoDTO> obtenerConteoPorTodasLasCelulas();

    @Query("SELECT t FROM TalentoCelula t WHERE t.celula.id_celula = :idCelula")
    List<TalentoCelula> findByCelulaIdCelula(@Param("idCelula") Long idCelula);
}
