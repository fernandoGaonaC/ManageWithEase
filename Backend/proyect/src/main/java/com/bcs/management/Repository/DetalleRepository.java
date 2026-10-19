package com.bcs.management.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bcs.management.Entity.DetalleIniciativa;

@Repository
public interface DetalleRepository extends JpaRepository<DetalleIniciativa, Long> {

    @Query("SELECT d FROM DetalleIniciativa d WHERE d.iniciativa.id_planview = :idPlanview")
    List<DetalleIniciativa> findByIniciativa(@Param("idPlanview") Long idPlanview);



   
    @Query("SELECT d FROM DetalleIniciativa d WHERE d.talento.usuario = :usuario")
    List<DetalleIniciativa> findByTalento(@Param("usuario") String usuario);
}


