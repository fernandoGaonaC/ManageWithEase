package com.bcs.managment.Service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bcs.managment.DTO.TribuDTO;
import com.bcs.managment.Entity.Tribu;
import com.bcs.managment.Repository.TribuRepository;

@Service 
public class TribuService {
    
    private final TribuRepository repository;
    
    public TribuService(TribuRepository repository){
        this.repository = repository;
    }
  
    public List<Tribu> getAllTribus(){
        return repository.findAll();
    }

    public Tribu getTribuById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tribu no encontrada con el ID: " + id));
    }

    @Transactional 
    public Tribu guardar(TribuDTO dto){
        Tribu tri = new Tribu();
        tri.setId_tribu(dto.getId_tribu());
        tri.setNombre(dto.getNombre());
        return repository.save(tri);
    }

    // 1. CORREGIDO: Ahora recibe TribuDTO para mantener el estándar del proyecto
    @Transactional 
    public Tribu actualizarTribu(Long id, TribuDTO dto) {
        Tribu tribuExistente = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("No se puede actualizar. Tribu no encontrada con ID: " + id));
    
        // Actualizamos los campos basados en el DTO recibido
        tribuExistente.setNombre(dto.getNombre());
        
        return repository.save(tribuExistente);
    }

    @Transactional 
    public void eliminarTribu(long id){
        if (!repository.existsById(id)) {
            throw new RuntimeException("No se puede eliminar. Tribu no encontrada con ID: " + id);
        }
        repository.deleteById(id);
    }
}
