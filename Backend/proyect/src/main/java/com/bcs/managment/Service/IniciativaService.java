package com.bcs.managment.Service;

import java.util.ArrayList;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bcs.managment.Entity.Iniciativa;
import com.bcs.managment.Repository.IniciativaRepository;


@Service 
public class IniciativaService {
    
    IniciativaRepository repository;
    
    public IniciativaService(IniciativaRepository repository){
        this.repository=repository;
    }
    public ArrayList<Iniciativa>getAllIniciativas(){
        return repository.findAll();
    }
    @Transactional 
    public Iniciativa guardar(Iniciativa ini){
        return repository.save(ini);
    }
    @Transactional 
    public void eliminarIniciativa(long id){
        repository.deleteById(id);
    }
}
