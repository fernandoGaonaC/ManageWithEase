package com.bcs.management.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.bcs.management.Entity.TalentoCelula;
@Repository 
public interface TalentoCelulaRepository  extends JpaRepository <TalentoCelula,Long>{
    
}
