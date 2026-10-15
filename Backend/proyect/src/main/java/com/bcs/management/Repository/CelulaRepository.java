package com.bcs.management.Repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.bcs.management.Entity.Celula;
@Repository 
public interface CelulaRepository extends  JpaRepository<Celula,Long>{
      
}
