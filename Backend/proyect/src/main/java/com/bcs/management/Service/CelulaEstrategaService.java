package com.bcs.management.Service;

import org.springframework.stereotype.Service;

import com.bcs.management.Repository.CelulaEstrategasRepository;

import jakarta.transaction.Transactional;

@Service 
public class CelulaEstrategaService {
    private final CelulaEstrategasRepository ce_repo;

    public  CelulaEstrategaService(CelulaEstrategasRepository ce_repo){
        this.ce_repo=ce_repo;
    }
    @Transactional 
    public void Crear(){
        ce_repo.save(null);
    }
    public void ObtenerTodos(){
        ce_repo.findAll();
    }
    public void ObtenerPorID(){
        ce_repo.findById(null);
    }
    @Transactional 
    public void Eliminar(){
        ce_repo.deleteAllById(null);
    }
    @Transactional 
    public void Actualizar(){
        ce_repo.findById(null);
        ce_repo.save(null);
    }

}

