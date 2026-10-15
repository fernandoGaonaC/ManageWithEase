package com.bcs.management.Service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bcs.management.DTO.SoporteDTO;
import com.bcs.management.Entity.Soporte;
import com.bcs.management.Entity.Talento;
import com.bcs.management.Repository.SoporteRepository;
import com.bcs.management.Repository.TalentoRepository;

@Service 
public class SoporteService {

    private final SoporteRepository repositorio;
    private final TalentoRepository talentos_repo;

    public SoporteService(SoporteRepository repositorio, TalentoRepository talentos_repo) {
        this.repositorio = repositorio;
        this.talentos_repo = talentos_repo;
    }  

    public List<Soporte> getAllSoporte() {
        return repositorio.findAll();
    }

    public Soporte getSoporteById(Long id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new RuntimeException("Soporte no encontrado con el ID: " + id));
    }

    @Transactional 
    public Soporte createSoporte(SoporteDTO dto) {
        Talento talento = talentos_repo.findById(dto.getId_talento())
                .orElseThrow(() -> new RuntimeException("No se ha encontrado el talento con este usuario: " + dto.getId_talento()));
        
        Soporte soporte = new Soporte();
        soporte.setTalento(talento);        
        soporte.setId_soporte(dto.getId_soporte());
        soporte.setFecha_inicio(dto.getFecha_inicio());
        soporte.setFecha_fin(dto.getFecha_fin());
        
        return repositorio.save(soporte);
    }

    @Transactional 
    public Soporte updateSoporte(Long id, SoporteDTO dto) {
        // 1. Buscamos el soporte existente por el ID de la URL
        Soporte soporteExistente = repositorio.findById(id)
                .orElseThrow(() -> new RuntimeException("No se puede actualizar. Soporte no encontrado con ID: " + id));
        
        // 2. Buscamos el talento asociado que viene en el DTO por si cambió
        Talento talento = talentos_repo.findById(dto.getId_talento())
                .orElseThrow(() -> new RuntimeException("No se ha encontrado el talento con este usuario: " + dto.getId_talento()));
        
    
        soporteExistente.setTalento(talento);
        soporteExistente.setFecha_inicio(dto.getFecha_inicio());
        soporteExistente.setFecha_fin(dto.getFecha_fin());
        
        return repositorio.save(soporteExistente);
    }

    @Transactional 
    public void deleteSoporte(Long id) {
        if (!repositorio.existsById(id)) {
            throw new RuntimeException("No se puede eliminar. Soporte no encontrado con ID: " + id);
        }
        repositorio.deleteById(id);
    }
}
