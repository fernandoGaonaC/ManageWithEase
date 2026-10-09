package com.bcs.managment.Repository;



import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.bcs.managment.Entity.Tribu;
@Repository 
public interface TribuRepository  extends JpaRepository<Tribu, Long>{


}
