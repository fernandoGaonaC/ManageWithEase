package com.bcs.managment.Repository;

import java.util.ArrayList;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.bcs.managment.Entity.Iniciativa;

@Repository 
public interface IniciativaRepository extends JpaRepository<Iniciativa,Long> {
    public ArrayList<Iniciativa> findAll();
    public Iniciativa save(Iniciativa ini);
}
