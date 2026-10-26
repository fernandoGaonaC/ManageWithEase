package com.bcs.management.Service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bcs.management.DTO.DetalleIniciativaDTO;
import com.bcs.management.DTO.DetalleIniciativaResponseDTO;
import com.bcs.management.Entity.DetalleIniciativa;
import com.bcs.management.Entity.Iniciativa;
import com.bcs.management.Entity.Talento;
import com.bcs.management.Repository.DetalleRepository;
import com.bcs.management.Repository.IniciativaRepository;
import com.bcs.management.Repository.TalentoRepository;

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

    @Transactional(readOnly = true)
    public List<DetalleIniciativaResponseDTO> listarDetalles() {
        return detalleRepository.findAll().stream()
                .map(this::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<DetalleIniciativaResponseDTO> listarPorIniciativa(Long idPlanview) {
        return detalleRepository.findByIniciativaPlanview(idPlanview).stream()
                .map(this::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<DetalleIniciativaResponseDTO> listarPorTalento(String usuario) {
        return detalleRepository.findByTalentoUsuario(usuario).stream()
                .map(this::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public DetalleIniciativaResponseDTO buscarPorId(Long id) {
        return toDTO(buscarEntidad(id));
    }

    @Transactional
    public DetalleIniciativaResponseDTO guardar(DetalleIniciativaDTO dto) {
        DetalleIniciativa detalle = new DetalleIniciativa();
        aplicarCampos(detalle, dto);

        return toDTO(detalleRepository.save(detalle));
    }

    @Transactional
    public DetalleIniciativaResponseDTO actualizar(Long id, DetalleIniciativaDTO dto) {
        DetalleIniciativa detalle = buscarEntidad(id);
        aplicarCampos(detalle, dto);

        return toDTO(detalleRepository.save(detalle));
    }

    @Transactional
    public void eliminar(Long id) {
        if (!detalleRepository.existsById(id)) {
            throw new RuntimeException("No se puede eliminar. Detalle no encontrado con ID: " + id);
        }
        detalleRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public double calcularOcupacion(String usuario) {
        return detalleRepository.findByTalentoUsuario(usuario).stream()
                .mapToDouble(detalle -> calcularCargaReal(
                        detalle.getPorcentaje_participacion(),
                        detalle.getIniciativa()))
                .sum();
    }

    public DetalleIniciativaResponseDTO toDTO(DetalleIniciativa detalle) {
        return new DetalleIniciativaResponseDTO(
                detalle.getId(),
                detalle.getIniciativa().getPlanview(),
                detalle.getTalento().getUsuario(),
                detalle.getPorcentaje_participacion(),
                calcularCargaReal(detalle.getPorcentaje_participacion(), detalle.getIniciativa())
        );
    }

    private void aplicarCampos(DetalleIniciativa detalle, DetalleIniciativaDTO dto) {
        Iniciativa iniciativa = iniciativaRepository.findByPlanview(dto.id_planview())
                .orElseThrow(() -> new RuntimeException("Iniciativa no encontrada con el ID Planview: " + dto.id_planview()));
        Talento talento = talentoRepository.findByUsuario(dto.usuario())
                .orElseThrow(() -> new RuntimeException("Talento no encontrado con el usuario: " + dto.usuario()));

        validarCargaDisponible(dto.usuario(), dto.porcentaje_participacion(), detalle.getId());

        detalle.setIniciativa(iniciativa);
        detalle.setTalento(talento);
        detalle.setPorcentaje_participacion(dto.porcentaje_participacion());
        detalle.setCarga_real(calcularCargaReal(dto.porcentaje_participacion(), iniciativa));
    }

    private DetalleIniciativa buscarEntidad(Long id) {
        return detalleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("No se ha encontrado el detalle con ID: " + id));
    }

    private double calcularCargaReal(double porcentajeParticipacion, Iniciativa iniciativa) {
        double avance = iniciativaService.calcularPorcentajeProyecto(iniciativa);
        return porcentajeParticipacion * (1 - avance);
    }

    private void validarCargaDisponible(String usuario, double porcentaje, Long idActual) {
        if (porcentaje < 0) {
            throw new RuntimeException("El porcentaje de participación no puede ser negativo.");
        }

        double asignado = detalleRepository.findByTalentoUsuario(usuario).stream()
                .filter(detalle -> idActual == null || !idActual.equals(detalle.getId()))
                .mapToDouble(DetalleIniciativa::getPorcentaje_participacion)
                .sum();

        if (asignado + porcentaje > 100) {
            double disponible = Math.max(0, 100 - asignado);
            throw new RuntimeException(String.format(
                    "El talento ya tiene %.2f%% asignado. Solo puede asignarse un máximo de %.2f%%.",
                    asignado,
                    disponible));
        }
    }
}
