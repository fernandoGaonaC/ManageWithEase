package com.bcs.management.Repository;



import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.bcs.management.Entity.Tribu;
@Repository 
public interface TribuRepository  extends JpaRepository<Tribu, Long>{


}
