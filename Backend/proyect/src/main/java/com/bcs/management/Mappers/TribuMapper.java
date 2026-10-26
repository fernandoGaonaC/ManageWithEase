package com.bcs.management.Mappers;

import org.springframework.stereotype.Component;

import com.bcs.management.DTO.Tribu.TribuRequest;
import com.bcs.management.DTO.Tribu.TribuResponse;
import com.bcs.management.Entity.Tribu;

@Component 
public class TribuMapper {
    public TribuResponse toDTO(Tribu tri) {
        if (tri == null) return null; 
        
    
        Long idLider = tri.getLider() != null ? tri.getLider().getId() : null;
        
       
        return new TribuResponse(
            tri.getId_tribu(), 
            tri.getNombre(), 
            idLider
        );
    }
 public Tribu toEntity(TribuRequest dto) { 
        if (dto == null) return null;
        Tribu tribu = new Tribu();
        tribu.setNombre(dto.nombre());
      
        return tribu;
    }
}
