package com.bcs.managment.Service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.bcs.managment.DTO.TalentoCelulaDTO;
import com.bcs.managment.Entity.Celula;
import com.bcs.managment.Entity.Talento;
import com.bcs.managment.Entity.TalentoCelula;
import com.bcs.managment.Repository.CelulaRepository;
import com.bcs.managment.Repository.TalentoCelulaRepository;
import com.bcs.managment.Repository.TalentoRepository;

import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor 
public class TalentoCelulaService {
    private final TalentoCelulaRepository t_repo;
    private final TalentoRepository ta_repo;
    private final CelulaRepository c_repo;
    
    public List<TalentoCelula> listarTodo(){
        return t_repo.findAll();
    }

    public TalentoCelula agregar(TalentoCelulaDTO dto){
        Celula cel = c_repo.findById(dto.getId_celula())
            .orElseThrow(() -> new RuntimeException("No se pudo encontrar la célula"));
        Talento tal = ta_repo.findById(dto.getId_talento())
            .orElseThrow(() -> new RuntimeException("No se ha encontrado el talento asignado"));
            
        TalentoCelula talentoc = new TalentoCelula();
        talentoc.setId(dto.getId());
        talentoc.setCelula(cel);
        talentoc.setTalento(tal);
        return t_repo.save(talentoc);
    }

    public TalentoCelula buscarPorId(long id){
       
        return t_repo.findById(id)
            .orElseThrow(() -> new RuntimeException("No se ha encontrado este dato"));
    } 

    public void eliminar(Long id){
        t_repo.deleteById(id);
    }

    public TalentoCelula editar(Long id, TalentoCelulaDTO dto){
  
        TalentoCelula tal_c = t_repo.findById(id)
            .orElseThrow(() -> new RuntimeException("No se encuentra el registro a editar"));
        
        Celula cel = c_repo.findById(dto.getId_celula())
            .orElseThrow(() -> new RuntimeException("No se pudo encontrar la nueva célula"));
        Talento tal = ta_repo.findById(dto.getId_talento())
            .orElseThrow(() -> new RuntimeException("No se ha encontrado el nuevo talento asignado"));
        
    
        tal_c.setCelula(cel);
        tal_c.setTalento(tal);
        
      
        return t_repo.save(tal_c);
    }
}
