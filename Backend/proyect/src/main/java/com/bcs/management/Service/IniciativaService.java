package com.bcs.management.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bcs.management.DTO.IniciativaDTO;
import com.bcs.management.DTO.IniciativaResponseDTO;
import com.bcs.management.Entity.Celula;
import com.bcs.management.Entity.Iniciativa;
import com.bcs.management.Entity.Talento;
import com.bcs.management.Repository.CelulaRepository;
import com.bcs.management.Repository.IniciativaRepository;
import com.bcs.management.Repository.TalentoRepository;

@Service
public class IniciativaService {

    private final IniciativaRepository repository;
    private final CelulaRepository celulaRepository;
    private final TalentoRepository talentoRepository;

    public IniciativaService(IniciativaRepository repository,
                             CelulaRepository celulaRepository,
                             TalentoRepository talentoRepository) {
        this.repository = repository;
        this.celulaRepository = celulaRepository;
        this.talentoRepository = talentoRepository;
    }

    @Transactional(readOnly = true)
    public List<IniciativaResponseDTO> getAllIniciativas() {
        return repository.findAll().stream()
                .peek(this::recalcularPorcentajeProyecto)
                .map(this::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public IniciativaResponseDTO getIniciativaById(long idPlanview) {
        return toDTO(buscarEntidad(idPlanview));
    }

    @Transactional
    public IniciativaResponseDTO guardar(IniciativaDTO dto) {
        if (repository.existsByPlanview(dto.id_planview())) {
            throw new RuntimeException("Ya existe una iniciativa con el ID Planview: " + dto.id_planview());
        }

        Iniciativa iniciativa = new Iniciativa();
        iniciativa.setPlanview(dto.id_planview());
        aplicarCampos(iniciativa, dto);

        return toDTO(repository.save(iniciativa));
    }

    @Transactional
    public IniciativaResponseDTO actualizarIniciativa(long idPlanview, IniciativaDTO dto) {
        Iniciativa iniciativa = buscarEntidad(idPlanview);
        aplicarCampos(iniciativa, dto);

        return toDTO(repository.save(iniciativa));
    }

    @Transactional
    public void eliminarIniciativa(long idPlanview) {
        Iniciativa iniciativa = buscarEntidad(idPlanview);
        repository.delete(iniciativa);
    }

    public double calcularPorcentajeProyecto(Iniciativa iniciativa) {
        LocalDate inicio = iniciativa.getFecha_inicio();
        LocalDate fin = iniciativa.getFecha_fin();

        if (inicio == null || fin == null) {
            return 0.0;
        }

        long duracion = ChronoUnit.DAYS.between(inicio, fin);
        long transcurridos = ChronoUnit.DAYS.between(inicio, LocalDate.now());

        if (duracion <= 0) {
            return transcurridos >= 0 ? 1.0 : 0.0;
        }

        double avance = (double) transcurridos / (double) duracion;
        return Math.max(0.0, Math.min(1.0, avance));
    }

    private void recalcularPorcentajeProyecto(Iniciativa iniciativa) {
        iniciativa.setPorcentaje_proyecto(calcularPorcentajeProyecto(iniciativa));
    }

    private Iniciativa buscarEntidad(long idPlanview) {
        Iniciativa iniciativa = repository.findByPlanview(idPlanview)
                .orElseThrow(() -> new RuntimeException("Iniciativa no encontrada con el ID Planview: " + idPlanview));
        recalcularPorcentajeProyecto(iniciativa);
        return iniciativa;
    }

    private void aplicarCampos(Iniciativa iniciativa, IniciativaDTO dto) {
        iniciativa.setNombre(dto.nombre());
        iniciativa.setEstado(dto.estado());
        iniciativa.setPersonas(dto.personas());
        iniciativa.setCapacidad(dto.capacidad());
        iniciativa.setDescripcion(dto.descripcion());
        iniciativa.setSeguimiento(dto.seguimiento());
        iniciativa.setFecha_inicio(dto.fecha_inicio());
        iniciativa.setFecha_fin(dto.fecha_fin());
        iniciativa.setTalento(resolverTalento(dto.id_talento()));
        iniciativa.setCelula(resolverCelula(dto.id_celula()));
        recalcularPorcentajeProyecto(iniciativa);
    }

    private Talento resolverTalento(String usuario) {
        return talentoRepository.findByUsuario(usuario)
                .orElseThrow(() -> new RuntimeException("No se encontró el talento con usuario: " + usuario));
    }

    private Celula resolverCelula(Long idCelula) {
        if (idCelula == null) {
            throw new RuntimeException("El ID de la célula es obligatorio.");
        }
        return celulaRepository.findById(idCelula)
                .orElseThrow(() -> new RuntimeException("No se encontró la célula con ID: " + idCelula));
    }

    private IniciativaResponseDTO toDTO(Iniciativa iniciativa) {
        return new IniciativaResponseDTO(
                iniciativa.getId(),
                iniciativa.getPlanview(),
                iniciativa.getNombre(),
                iniciativa.getEstado(),
                iniciativa.getPersonas(),
                iniciativa.getCapacidad(),
                iniciativa.getPorcentaje_proyecto(),
                iniciativa.getDescripcion(),
                iniciativa.getSeguimiento(),
                iniciativa.getFecha_inicio(),
                iniciativa.getFecha_fin(),
                iniciativa.getTalento().getUsuario(),
                iniciativa.getCelula().getId_celula()
        );
    }
}
