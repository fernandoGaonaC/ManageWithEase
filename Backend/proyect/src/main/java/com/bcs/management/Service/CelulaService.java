package com.bcs.management.Service;

import java.util.List; // 1. Cambiado ArrayList por la interfaz List

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bcs.management.DTO.CelulaDTO;
import com.bcs.management.Entity.Celula;
import com.bcs.management.Entity.Tribu;
import com.bcs.management.Repository.CelulaRepository;
import com.bcs.management.Repository.TribuRepository;

@Service 
public class CelulaService {
    @Autowired 
    private final CelulaRepository repository;
    private final TribuRepository tribuRepository;
    
    public CelulaService(CelulaRepository repository, TribuRepository tribuRepository){
        this.repository = repository;
        this.tribuRepository = tribuRepository;
    }

    // 2. Retorna una List limpia sin necesidad de hacer casteos forzados
    public List<Celula> getAllCelulas(){
        return repository.findAll();
    }

    // 3. Método para buscar por ID una sola célula (Útil para el controlador)
    public Celula getCelulaById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Célula no encontrada con ID: " + id));
    }

    @Transactional 
    public Celula guardar(CelulaDTO dto){
        Tribu tribuExistente = tribuRepository.findById(dto.id_tribu())
            .orElseThrow(() -> new RuntimeException("No se encontró la Tribu con ID: " + dto.id_tribu()));
        
        Celula celula = new Celula();
        celula.setId_celula(dto.id_celula());
        celula.setNombre(dto.nombre());
        celula.setTribu(tribuExistente);
        
        return repository.save(celula);
    }

    // 4. Se agrega el método Actualizar que faltaba implementar
    @Transactional 
    public Celula actualizar(Long id, CelulaDTO dto) {
        Celula celulaExistente = repository.findById(id)
            .orElseThrow(() -> new RuntimeException("No se puede actualizar. Célula no encontrada con ID: " + id));
            
        Tribu tribuExistente = tribuRepository.findById(dto.id_tribu())
            .orElseThrow(() -> new RuntimeException("No se encontró la Tribu con ID: " + dto.id_tribu()));
            
        celulaExistente.setNombre(dto.nombre());
        celulaExistente.setTribu(tribuExistente);
        
        return repository.save(celulaExistente);
    }

    @Transactional 
    public void eliminarCelula(long id){
        // 5. Agregamos validación previa antes de eliminar
        if (!repository.existsById(id)) {
            throw new RuntimeException("No se puede eliminar. Célula no encontrada con ID: " + id);
        }
        repository.deleteById(id);
    }
}
