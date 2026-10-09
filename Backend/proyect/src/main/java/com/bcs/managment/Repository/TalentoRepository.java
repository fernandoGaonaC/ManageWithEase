package com.bcs.managment.Repository;
import org.springframework.stereotype.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.bcs.managment.Entity.Talento;

@Repository 
public interface TalentoRepository extends JpaRepository<Talento, String> {



}
