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
    private final IniciativaService iniciativaService;

    public DetalleService(DetalleRepository detalleRepository, 
                          IniciativaRepository iniciativaRepository, 
                          TalentoRepository talentoRepository,
                          IniciativaService iniciativaService) {
        this.detalleRepository = detalleRepository;
        this.iniciativaRepository = iniciativaRepository;
        this.talentoRepository = talentoRepository;
        this.iniciativaService = iniciativaService;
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
        dto.setCarga_real(calcularCargaReal(detalle.getPorcentaje_participacion(), detalle.getIniciativa()));
        return dto;
    }

    /**
     * Carga real = porcentaje de participación en la iniciativa * (1 - avance del proyecto).
     */
    private double calcularCargaReal(double porcentajeParticipacion, Iniciativa iniciativa) {
        double avance = iniciativaService.calcularPorcentajeProyecto(iniciativa);
        return porcentajeParticipacion * (1 - avance);
    }

    /**
     * Ocupación del talento = suma de la carga real en todas las iniciativas
     * en las que está vinculado.
     */
    public double calcularOcupacion(String usuario) {
        return detalleRepository.findByTalento(usuario).stream()
            .mapToDouble(detalle -> calcularCargaReal(
                detalle.getPorcentaje_participacion(),
                detalle.getIniciativa()
            ))
            .sum();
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
        validarCargaDisponible(dto.getUsuario(), dto.getPorcentaje_participacion(), null);
        det.setPorcentaje_participacion(dto.getPorcentaje_participacion());
        det.setCarga_real(calcularCargaReal(dto.getPorcentaje_participacion(), ini));
        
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
    validarCargaDisponible(dto.getUsuario(), dto.getPorcentaje_participacion(), id);
    det.setPorcentaje_participacion(dto.getPorcentaje_participacion());
    det.setCarga_real(calcularCargaReal(dto.getPorcentaje_participacion(), ini));

    return detalleRepository.save(det);
}

    private void validarCargaDisponible(String usuario, double porcentaje, Long idActual) {
        if (porcentaje < 0) {
            throw new RuntimeException("El porcentaje de participación no puede ser negativo.");
        }

        double asignado = detalleRepository.findByTalento(usuario).stream()
            .filter(detalle -> idActual == null || !idActual.equals(detalle.getId()))
            .mapToDouble(DetalleIniciativa::getPorcentaje_participacion)
            .sum();

        if (asignado + porcentaje > 100) {
            double disponible = Math.max(0, 100 - asignado);
            throw new RuntimeException(String.format(
                "El talento ya tiene %.2f%% asignado. Solo puede asignarse un máximo de %.2f%%.",
                asignado,
                disponible
            ));
        }
    }
}
