package com.bcs.management.Service;

import org.springframework.stereotype.Service;

import com.bcs.management.Repository.TribuFacilitadoresRepository;

import jakarta.transaction.Transactional;

@Service 
public class TribuFacilitadorService {
private final TribuFacilitadoresRepository t_repo;
public TribuFacilitadorService(TribuFacilitadoresRepository t_repo){
this.t_repo=t_repo;
}
    @Transactional 
    public void Crear(){
        t_repo.save(null);
    }
    public void ObtenerTodos(){
        t_repo.findAll();
    }
    public void ObtenerPorID(){
        t_repo.findById(null);
    }
    @Transactional 
    public void Eliminar(){
        t_repo.deleteAllById(null);
    }
    @Transactional 
    public void Actualizar(){
        t_repo.findById(null);
        t_repo.save(null);
    }

}
