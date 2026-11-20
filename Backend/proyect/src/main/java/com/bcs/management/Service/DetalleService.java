package com.bcs.management.Service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bcs.management.DTO.Detalle.DetalleRequest;
import com.bcs.management.DTO.Detalle.DetalleResponse;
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
    public List<DetalleResponse> listarDetalles() {
        return detalleRepository.findAll().stream()
                .map(this::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<DetalleResponse> listarPorIniciativa(Long idPlanview) {
        return detalleRepository.findByIniciativaPlanview(idPlanview).stream()
                .map(this::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<DetalleResponse> listarPorTalento(Long idTalento) {
        return detalleRepository.findByTalentoId(idTalento).stream()
                .map(this::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public DetalleResponse buscarPorId(Long id) {
        return toDTO(buscarEntidad(id));
    }

    @Transactional
    public DetalleResponse guardar(DetalleRequest dto) {
        DetalleIniciativa detalle = new DetalleIniciativa();
        aplicarCampos(detalle, dto);

        return toDTO(detalleRepository.save(detalle));
    }

    @Transactional
    public DetalleResponse actualizar(Long id, DetalleRequest dto) {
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
    public double calcularOcupacion(Long idTalento) {
        return detalleRepository.findByTalentoId(idTalento).stream()
                .mapToDouble(detalle -> calcularCargaReal(
                        detalle.getPorcentaje_participacion(),
                        detalle.getIniciativa()))
                .sum();
    }

    public DetalleResponse toDTO(DetalleIniciativa detalle) {
        return new DetalleResponse(
                detalle.getId(),
                detalle.getIniciativa().getPlanview(),
                detalle.getTalento().getId(),
                detalle.getPorcentaje_participacion(),
                calcularCargaReal(detalle.getPorcentaje_participacion(), detalle.getIniciativa())
        );
    }

    private void aplicarCampos(DetalleIniciativa detalle, DetalleRequest dto) {
        Iniciativa iniciativa = iniciativaRepository.findByPlanview(dto.id_planview())
                .orElseThrow(() -> new RuntimeException("Iniciativa no encontrada con el ID Planview: " + dto.id_planview()));
        Talento talento = talentoRepository.findById(dto.id_talento())
                .orElseThrow(() -> new RuntimeException("Talento no encontrado con el ID: " + dto.id_talento()));

        validarTalentoNoRepetido(iniciativa, dto.id_talento(), detalle.getId());
        validarCantidadPersonas(iniciativa, detalle.getId());
        validarCargaDisponible(dto.id_talento(), dto.porcentaje_participacion(), detalle.getId());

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
        if (iniciativaService.estaCulminada(iniciativa)) {
            return 0.0;
        }
        double avance = iniciativaService.calcularPorcentajeProyecto(iniciativa);
        return porcentajeParticipacion * (1 - avance);
    }

    private void validarTalentoNoRepetido(Iniciativa iniciativa, Long idTalento, Long idActual) {
        boolean repetido = detalleRepository.findByIniciativaPlanview(iniciativa.getPlanview()).stream()
                .filter(detalle -> idActual == null || !idActual.equals(detalle.getId()))
                .anyMatch(detalle -> detalle.getTalento().getId().equals(idTalento));

        if (repetido) {
            throw new RuntimeException("El talento ya está asignado a esta iniciativa.");
        }
    }

    private void validarCantidadPersonas(Iniciativa iniciativa, Long idActual) {
        double personas = iniciativa.getPersonas();
        long asignados = detalleRepository.findByIniciativaPlanview(iniciativa.getPlanview()).stream()
                .filter(detalle -> idActual == null || !idActual.equals(detalle.getId()))
                .count();

        if (asignados + 1 > personas) {
            throw new RuntimeException(String.format(
                    "La iniciativa \"%s\" permite %s persona(s) y ya tiene %d talento(s) asignado(s).",
                    iniciativa.getNombre(),
                    formatearCantidad(personas),
                    asignados));
        }
    }

    private String formatearCantidad(double cantidad) {
        return cantidad == Math.rint(cantidad)
                ? String.valueOf((long) cantidad)
                : String.valueOf(cantidad);
    }

    private void validarCargaDisponible(Long idTalento, double porcentaje, Long idActual) {
        if (porcentaje < 0) {
            throw new RuntimeException("El porcentaje de participación no puede ser negativo.");
        }

        double asignado = detalleRepository.findByTalentoId(idTalento).stream()
                .filter(detalle -> idActual == null || !idActual.equals(detalle.getId()))
                .filter(detalle -> !iniciativaService.estaCulminada(detalle.getIniciativa()))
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
