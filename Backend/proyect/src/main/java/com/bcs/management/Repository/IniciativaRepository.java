package com.bcs.management.Repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.bcs.management.Entity.Iniciativa;

@Repository
public interface IniciativaRepository extends JpaRepository<Iniciativa, Long> {

    Optional<Iniciativa> findByPlanview(long planview);

    boolean existsByPlanview(long planview);

}
