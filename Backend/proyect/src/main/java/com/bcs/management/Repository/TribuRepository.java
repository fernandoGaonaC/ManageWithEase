package com.bcs.management.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bcs.management.Entity.Tribu;

@Repository
public interface TribuRepository extends JpaRepository<Tribu, Long> {

    /* El id de la tribu no es autogenerado por la entidad, se asigna en el servicio. */
    @Query("SELECT COALESCE(MAX(t.id_tribu), 0) FROM Tribu t")
    long obtenerUltimoId();
}
