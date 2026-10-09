package com.bcs.managment.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.bcs.managment.Entity.TalentoCelula;
@Repository 
public interface TalentoCelulaRepository  extends JpaRepository <TalentoCelula,Long>{
    
}
