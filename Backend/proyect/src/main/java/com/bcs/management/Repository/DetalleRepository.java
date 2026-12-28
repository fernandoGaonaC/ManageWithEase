package com.bcs.management.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bcs.management.Entity.DetalleIniciativa;

@Repository
public interface DetalleRepository extends JpaRepository<DetalleIniciativa, Long> {

    @Query("SELECT d FROM DetalleIniciativa d WHERE d.iniciativa.planview = :planview")
    List<DetalleIniciativa> findByIniciativaPlanview(@Param("planview") Long planview);

    @Query("""
            SELECT d
            FROM DetalleIniciativa d
            JOIN FETCH d.iniciativa i
            WHERE d.talento.id = :idTalento
              AND i.activo = true
            """)
    List<DetalleIniciativa> findByTalentoId(@Param("idTalento") Long idTalento);

}
