package com.bcs.management.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.bcs.management.Entity.Especialidad;
@Repository 
public interface EspecialidadRepository extends  JpaRepository <Especialidad,Long>{

    boolean existsByNombre(String nombre);

    boolean existsByNombreAndIdNot(String nombre, Long id);
}
