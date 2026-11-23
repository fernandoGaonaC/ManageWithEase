package com.bcs.management.Repository;

import java.time.LocalDate;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bcs.management.Entity.Soporte;

@Repository
public interface SoporteRepository extends JpaRepository<Soporte, Long> {

    @Query("""
            select count(s)
            from Soporte s
            where s.talento.id = :idTalento
              and (:idExcluir is null or s.id_soporte <> :idExcluir)
              and s.fecha_inicio <= :fechaFin
              and s.fecha_fin >= :fechaInicio
            """)
    long contarSolapamientos(
            @Param("idTalento") Long idTalento,
            @Param("fechaInicio") LocalDate fechaInicio,
            @Param("fechaFin") LocalDate fechaFin,
            @Param("idExcluir") Long idExcluir);
}
