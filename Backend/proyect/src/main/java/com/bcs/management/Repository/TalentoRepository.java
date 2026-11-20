package com.bcs.management.Repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bcs.management.Entity.Talento;

public interface TalentoRepository extends JpaRepository<Talento, Long> {

    boolean existsByUsuario(String usuario);

}
