package com.bcs.managment.Repository;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;
import org.springframework.data.jpa.repository.JpaRepository;
import com.bcs.managment.Entity.Talento;

@Repository 
public interface TalentoRepositor extends JpaRepository<Talento, String> {

    public ArrayList<Talento> findAll() ;
       
    public Talento save(Talento talento) ;

    public void deleteById(String id) ;


}
