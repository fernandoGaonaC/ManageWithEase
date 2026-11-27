package com.bcs.management.Service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bcs.management.DTO.CelulaConteoDTO;
import com.bcs.management.DTO.TalentoCelula.TalentoCelulaRequest;
import com.bcs.management.DTO.TalentoCelula.TalentoCelulaResponse;
import com.bcs.management.Entity.Celula;
import com.bcs.management.Entity.Talento;
import com.bcs.management.Entity.TalentoCelula;
import com.bcs.management.Repository.CelulaRepository;
import com.bcs.management.Repository.TalentoCelulaRepository;
import com.bcs.management.Repository.TalentoRepository;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class TalentoCelulaService {

    private final TalentoCelulaRepository talentoCelulaRepository;
    private final TalentoRepository talentoRepository;
    private final CelulaRepository celulaRepository;

    public TalentoCelulaService(TalentoCelulaRepository talentoCelulaRepository,
                                TalentoRepository talentoRepository,
                                CelulaRepository celulaRepository) {
        this.talentoCelulaRepository = talentoCelulaRepository;
        this.talentoRepository = talentoRepository;
        this.celulaRepository = celulaRepository;
    }

    @Transactional(readOnly = true)
    public List<TalentoCelulaResponse> listarTodo() {
        log.debug("Consultando todas las asignaciones talento-célula");
        List<TalentoCelulaResponse> asignaciones = talentoCelulaRepository.findAll().stream()
                .map(this::toDTO)
                .toList();
        log.debug("Asignaciones talento-célula encontradas: {}", asignaciones.size());
        return asignaciones;
    }

    @Transactional(readOnly = true)
    public TalentoCelulaResponse buscarPorId(Long id) {
        log.debug("Consultando asignación talento-célula con ID: {}", id);
        return toDTO(buscarEntidad(id));
    }

    @Transactional
    public TalentoCelulaResponse agregar(TalentoCelulaRequest dto) {
        log.debug("Agregando talento {} a la célula {}", dto.id_talento(), dto.id_celula());
        TalentoCelula talentoCelula = new TalentoCelula();
        aplicarCampos(talentoCelula, dto);

        TalentoCelula asignacionGuardada = talentoCelulaRepository.save(talentoCelula);
        log.info("Talento {} agregado a la célula {} con ID de asignación {}",
                dto.id_talento(), dto.id_celula(), asignacionGuardada.getId());
        return toDTO(asignacionGuardada);
    }

    @Transactional
    public TalentoCelulaResponse actualizar(Long id, TalentoCelulaRequest dto) {
        log.debug("Actualizando asignación talento-célula con ID: {}", id);
        TalentoCelula talentoCelula = buscarEntidad(id);
        aplicarCampos(talentoCelula, dto);

        TalentoCelula asignacionActualizada = talentoCelulaRepository.save(talentoCelula);
        log.info("Asignación talento-célula actualizada con ID: {}", asignacionActualizada.getId());
        return toDTO(asignacionActualizada);
    }

    @Transactional
    public void eliminar(Long id) {
        log.debug("Eliminando asignación talento-célula con ID: {}", id);
        if (!talentoCelulaRepository.existsById(id)) {
            log.warn("No se puede eliminar la asignación talento-célula {}: no existe", id);
            throw new RuntimeException("No se puede eliminar. Registro talento-célula no encontrado con ID: " + id);
        }
        talentoCelulaRepository.deleteById(id);
        log.info("Asignación talento-célula eliminada con ID: {}", id);
    }

    @Transactional(readOnly = true)
    public List<CelulaConteoDTO> obtenerConteo() {
        log.debug("Consultando conteo de talentos por célula");
        List<CelulaConteoDTO> conteos = talentoCelulaRepository.obtenerConteoPorTodasLasCelulas();
        log.debug("Células con conteo: {}", conteos.size());
        return conteos;
    }

    @Transactional(readOnly = true)
    public List<TalentoCelulaResponse> obtenerPorCelula(Long idCelula) {
        log.debug("Consultando talentos de la célula con ID: {}", idCelula);
        List<TalentoCelulaResponse> asignaciones = talentoCelulaRepository.findByCelulaIdCelula(idCelula).stream()
                .map(this::toDTO)
                .toList();
        log.debug("Talentos encontrados en la célula {}: {}", idCelula, asignaciones.size());
        return asignaciones;
    }

    private TalentoCelula buscarEntidad(Long id) {
        return talentoCelulaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("No se ha encontrado el registro talento-célula con ID: " + id));
    }

    private void aplicarCampos(TalentoCelula talentoCelula, TalentoCelulaRequest dto) {
        Celula celula = celulaRepository.findById(dto.id_celula())
                .orElseThrow(() -> new RuntimeException("No se encontró la célula con ID: " + dto.id_celula()));
        Talento talento = talentoRepository.findById(dto.id_talento())
                .orElseThrow(() -> new RuntimeException("No se encontró el talento con ID: " + dto.id_talento()));

        validarTalentoNoRepetido(celula, dto.id_talento(), talentoCelula.getId());
        validarCantidadTalentos(celula, talentoCelula.getId());

        talentoCelula.setCelula(celula);
        talentoCelula.setTalento(talento);
        talentoCelula.setRolCelula(dto.rol_celula());
    }

    private void validarTalentoNoRepetido(Celula celula, Long idTalento, Long idActual) {
        boolean repetido = talentoCelulaRepository.findByCelulaIdCelula(celula.getId_celula()).stream()
                .filter(talentoCelula -> idActual == null || !idActual.equals(talentoCelula.getId()))
                .anyMatch(talentoCelula -> talentoCelula.getTalento().getId().equals(idTalento));

        if (repetido) {
            log.warn("No se puede asignar el talento {}: ya está en la célula {}",
                    idTalento, celula.getId_celula());
            throw new IllegalArgumentException(
                    "El talento ya está asignado a la célula \"" + celula.getNombre() + "\".");
        }
    }

    private void validarCantidadTalentos(Celula celula, Long idActual) {
        long asignados = talentoCelulaRepository.findByCelulaIdCelula(celula.getId_celula()).stream()
                .filter(talentoCelula -> idActual == null || !idActual.equals(talentoCelula.getId()))
                .count();

        if (asignados + 1 > celula.getTalentoRequerido()) {
            log.warn("No se puede asignar el talento a la célula {}: requiere {} y ya tiene {}",
                    celula.getId_celula(), celula.getTalentoRequerido(), asignados);
            throw new RuntimeException(String.format(
                    "La célula \"%s\" requiere %d talento(s) y ya tiene %d asignado(s).",
                    celula.getNombre(),
                    celula.getTalentoRequerido(),
                    asignados));
        }
    }

    private TalentoCelulaResponse toDTO(TalentoCelula talentoCelula) {
        return new TalentoCelulaResponse(
                talentoCelula.getId(),
                talentoCelula.getCelula().getId_celula(),
                talentoCelula.getTalento().getId(),
                talentoCelula.getRolCelula()
        );
    }
}
