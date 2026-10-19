package com.bcs.management.Service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.bcs.management.Repository.DetalleRepository;
import com.bcs.management.Repository.IniciativaRepository;
import com.bcs.management.Repository.TalentoRepository;
import com.bcs.management.DTO.DetalleIniciativaDTO;
import com.bcs.management.Entity.DetalleIniciativa;
import com.bcs.management.Entity.Iniciativa;
import com.bcs.management.Entity.Talento;

@Service
public class DetalleService {

    private final DetalleRepository detalleRepository;
    private final IniciativaRepository iniciativaRepository;
    private final TalentoRepository talentoRepository;

    public DetalleService(DetalleRepository detalleRepository, 
                          IniciativaRepository iniciativaRepository, 
                          TalentoRepository talentoRepository) {
        this.detalleRepository = detalleRepository;
        this.iniciativaRepository = iniciativaRepository;
        this.talentoRepository = talentoRepository;
    }

    public List<DetalleIniciativa> listarDetalles() {
        return detalleRepository.findAll();
    }

    public List<DetalleIniciativa> listarPorIniciativa(Long idPlanview) {
        return detalleRepository.findByIniciativa(idPlanview);
    }

    public List<DetalleIniciativa> ListarporTalento(String usuario){
        return detalleRepository.findByTalento(usuario);
    }


    public DetalleIniciativa buscarPorId(Long id) {
        return detalleRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("No se ha encontrado el detalle con ID: " + id));
    }

    public DetalleIniciativaDTO toDTO(DetalleIniciativa detalle) {
        DetalleIniciativaDTO dto = new DetalleIniciativaDTO();
        dto.setId(detalle.getId());
        dto.setId_planview(detalle.getIniciativa().getId_planview());
        dto.setUsuario(detalle.getTalento().getUsuario());
        dto.setPorcentaje_participacion(detalle.getPorcentaje_participacion());
        dto.setCarga_real(detalle.getCarga_real());
        return dto;
    }
    
    @Transactional
    public DetalleIniciativa guardar(DetalleIniciativaDTO dto) {
        Iniciativa ini = iniciativaRepository.findById(dto.getId_planview())
            .orElseThrow(() -> new RuntimeException("Iniciativa no encontrada"));

        Talento ta = talentoRepository.findById(dto.getUsuario())
            .orElseThrow(() -> new RuntimeException("Talento no encontrado"));

        DetalleIniciativa det = new DetalleIniciativa();
        det.setIniciativa(ini);
        det.setTalento(ta);
        det.setPorcentaje_participacion(dto.getPorcentaje_participacion());
        det.setCarga_real(dto.getCarga_real());
        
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
    det.setCarga_real(dto.getCarga_real());

    return detalleRepository.save(det);
}
}
