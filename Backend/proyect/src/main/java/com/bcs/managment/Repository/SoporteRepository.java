package com.bcs.managment.Repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.bcs.managment.Entity.Soporte;
@Repository 
public interface SoporteRepository  extends JpaRepository <Soporte,Long>{


}
