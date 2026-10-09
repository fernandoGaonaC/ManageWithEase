package com.bcs.managment.Repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.bcs.managment.Entity.Celula;
@Repository 
public interface CelulaRepository extends  JpaRepository<Celula,Long>{
      
}
