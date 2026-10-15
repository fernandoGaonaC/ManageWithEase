package com.bcs.management.Repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.bcs.management.Entity.Soporte;
@Repository 
public interface SoporteRepository  extends JpaRepository <Soporte,Long>{


}
