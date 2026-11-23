package com.bcs.management.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.bcs.management.Entity.TalentoEspecialidad;

public interface TalentoEspecialidadRepository extends JpaRepository<TalentoEspecialidad, Long> {

    @Query("SELECT COUNT(te) FROM TalentoEspecialidad te WHERE te.especialidad.id = :idEspecialidad")
    long contarPorEspecialidad(@Param("idEspecialidad") Long idEspecialidad);
}
