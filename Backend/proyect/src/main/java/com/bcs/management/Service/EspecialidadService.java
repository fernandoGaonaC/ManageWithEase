package com.bcs.management.Service;

import org.springframework.stereotype.Service;

import com.bcs.management.Repository.EspecialidadRepository;

import jakarta.transaction.Transactional;

@Service 
public class EspecialidadService {
    private final EspecialidadRepository e_repo;
    public EspecialidadService(EspecialidadRepository e_repo){
        this.e_repo=e_repo;
    }
    @Transactional 
    public void Crear(){
        e_repo.save(null);
    }
    public void ObtenerTodos(){
        e_repo.findAll();
    }
    public void ObtenerPorID(){
        e_repo.findById(null);
    }
    @Transactional 
    public void Eliminar(){
        e_repo.deleteAllById(null);
    }
    @Transactional 
    public void Actualizar(){
        e_repo.findById(null);
        e_repo.save(null);
    }
}
