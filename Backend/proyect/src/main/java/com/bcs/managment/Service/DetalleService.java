package com.bcs.managment.Service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;

import com.bcs.managment.Repository.DetalleRepository;
import com.bcs.managment.Repository.IniciativaRepository;
import com.bcs.managment.Repository.TalentoRepository;
import com.bcs.managment.DTO.DetalleIniciativaDTO;
import com.bcs.managment.Entity.DetalleIniciativa;
import com.bcs.managment.Entity.Iniciativa;
import com.bcs.managment.Entity.Talento;

@Service
@RequiredArgsConstructor // Genera el constructor para los atributos final automáticamente
public class DetalleService {

    private final DetalleRepository detalleRepository;
    private final IniciativaRepository iniciativaRepository;
    private final TalentoRepository talentoRepository;

    public List<DetalleIniciativa> listarDetalles() {
        return detalleRepository.findAll();
    }
    
    public DetalleIniciativa buscarPorId(Long id) {
        return detalleRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("No se ha encontrado el detalle con ID: " + id));
    }
    
    @Transactional
    public DetalleIniciativa guardar(DetalleIniciativaDTO dto) {
        Iniciativa ini = iniciativaRepository.findById(dto.getId_planview())
            .orElseThrow(() -> new RuntimeException("Iniciativa no encontrada"));

        Talento ta = talentoRepository.findById(dto.getUsuario())
            .orElseThrow(() -> new RuntimeException("Talento no encontrado"));

        DetalleIniciativa det = new DetalleIniciativa();
        det.setId(dto.getId());
        det.setIniciativa(ini);
        det.setTalento(ta);
        det.setPorcentaje_participacion(dto.getPorcentaje_participacion());
        det.setPorcentaje_proyecto(dto.getPorcentaje_proyecto());
        det.setCarga_real(dto.getCarga_real());
        det.setOcupacion(dto.getOcupacion());
        
        return detalleRepository.save(det);
    }

    @Transactional 
    public void eliminar(Long id) {
        if (!detalleRepository.existsById(id)) {
            throw new RuntimeException("No se puede eliminar. Detalle no encontrado.");
        }
        detalleRepository.deleteById(id);
    }

    @Transactional
public DetalleIniciativa actualizar(Long id, DetalleIniciativaDTO dto) {
    
    DetalleIniciativa det = detalleRepository.findById(id)
        .orElseThrow(() -> new RuntimeException(
            "No se ha encontrado el detalle con ID: " + id
        ));

    
    Iniciativa ini = iniciativaRepository.findById(dto.getId_planview())
        .orElseThrow(() -> new RuntimeException(
            "Iniciativa no encontrada"
        ));

    
    Talento ta = talentoRepository.findById(dto.getUsuario())
        .orElseThrow(() -> new RuntimeException(
            "Talento no encontrado"
        ));

    det.setIniciativa(ini);
    det.setTalento(ta);
    det.setPorcentaje_participacion(dto.getPorcentaje_participacion());
    det.setPorcentaje_proyecto(dto.getPorcentaje_proyecto());
    det.setCarga_real(dto.getCarga_real());
    det.setOcupacion(dto.getOcupacion());

    return detalleRepository.save(det);
}
}
