package com.bcs.managment.Service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bcs.managment.DTO.IniciativaDTO;
import com.bcs.managment.Entity.Celula;
import com.bcs.managment.Entity.Iniciativa;
import com.bcs.managment.Entity.Talento;
import com.bcs.managment.Repository.IniciativaRepository;
import com.bcs.managment.Repository.TalentoRepository;
import com.bcs.managment.Repository.CelulaRepository;

@Service 
public class IniciativaService {
    
    private final IniciativaRepository repository;
    private final CelulaRepository cel_repo;
    private final TalentoRepository tal_repo;
    
    public IniciativaService(IniciativaRepository repository, CelulaRepository cel_repo, TalentoRepository tal_repo) {
        this.repository = repository;
        this.cel_repo = cel_repo;
        this.tal_repo = tal_repo;
    }
    
    public List<Iniciativa> getAllIniciativas() {
        return repository.findAll();
    }

    public Iniciativa getIniciativaById(long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Iniciativa no encontrada con el ID: " + id));
    }

    @Transactional 
    public Iniciativa guardar(IniciativaDTO dto) {
        Talento tal = tal_repo.findById(dto.getId_talento())
                .orElseThrow(() -> new RuntimeException("No se ha encontrado el talento"));
        
        // 1. CORREGIDO: Se añade el punto y coma faltante al final
        Celula cel = cel_repo.findById(dto.getId_celula())
                .orElseThrow(() -> new RuntimeException("No se ha encontrado la célula correspondiente")); 
        
        Iniciativa ini = new Iniciativa();
        ini.setId_planview(dto.getId_planview());
        ini.setNombre(dto.getNombre());
        ini.setEstado(dto.getEstado());
        ini.setPersonas(dto.getPersonas());
        ini.setCapacidad(dto.getCapacidad());
        ini.setDescripcion(dto.getDescripcion());
        ini.setSeguimiento(dto.getSeguimiento());
        ini.setFecha_inicio(dto.getFecha_inicio());       
        ini.setFecha_fin(dto.getFecha_fin());
        ini.setTalento(tal);
        ini.setCelula(cel);
        
        return repository.save(ini);
    }

    @Transactional 
    // 2. MEJORADO: Ahora recibe IniciativaDTO para poder actualizar todas las nuevas propiedades y relaciones correctamente
    public Iniciativa actualizarIniciativa(long id, IniciativaDTO dto) {
        Iniciativa iniciativaExistente = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("No se puede actualizar. Iniciativa no encontrada con ID: " + id));
        
        Talento tal = tal_repo.findById(dto.getId_talento())
                .orElseThrow(() -> new RuntimeException("No se ha encontrado el talento para actualizar"));
        
        Celula cel = cel_repo.findById(dto.getId_celula())
                .orElseThrow(() -> new RuntimeException("No se ha encontrado la célula para actualizar"));
        
       
        iniciativaExistente.setNombre(dto.getNombre());
        iniciativaExistente.setEstado(dto.getEstado());
        iniciativaExistente.setPersonas(dto.getPersonas());
        iniciativaExistente.setCapacidad(dto.getCapacidad());
        iniciativaExistente.setDescripcion(dto.getDescripcion());
        iniciativaExistente.setSeguimiento(dto.getSeguimiento());
        iniciativaExistente.setFecha_inicio(dto.getFecha_inicio());       
        iniciativaExistente.setFecha_fin(dto.getFecha_fin());
        iniciativaExistente.setTalento(tal);
        iniciativaExistente.setCelula(cel);
        
        return repository.save(iniciativaExistente);
    }

    @Transactional 
    public void eliminarIniciativa(long id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("No se puede eliminar. Iniciativa no encontrada con ID: " + id);
        }
        repository.deleteById(id);
    }
}
