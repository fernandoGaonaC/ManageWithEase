package com.bcs.management.Service;

import org.springframework.stereotype.Service;

import com.bcs.management.Repository.TalentoEspecialidadRepository;

import jakarta.transaction.Transactional;

@Service 
public class TalentoEspecialidadService {
private final TalentoEspecialidadRepository te_repo;
public TalentoEspecialidadService (TalentoEspecialidadRepository te_repo){
this.te_repo=te_repo;
}
    @Transactional 
    public void Crear(){
        te_repo.save(null);
    }
    public void ObtenerTodos(){
        te_repo.findAll();
    }
    public void ObtenerPorID(){
        te_repo.findById(null);
    }
    @Transactional 
    public void Eliminar(){
        te_repo.deleteAllById(null);
    }
    @Transactional 
    public void Actualizar(){
        te_repo.findById(null);
        te_repo.save(null);
    }
}
