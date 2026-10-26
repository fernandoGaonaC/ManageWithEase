package com.bcs.management.Repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.bcs.management.Entity.Talento;

@Repository
public interface TalentoRepository extends JpaRepository<Talento, Long> {

    Optional<Talento> findByUsuario(String usuario);

    boolean existsByUsuario(String usuario);

}
