package com.bcs.management.Repository;
import org.springframework.stereotype.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.bcs.management.Entity.Talento;

@Repository 
public interface TalentoRepository extends JpaRepository<Talento, String> {



}
