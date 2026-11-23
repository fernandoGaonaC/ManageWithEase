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
        return talentoCelulaRepository.findAll().stream()
                .map(this::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public TalentoCelulaResponse buscarPorId(Long id) {
        return toDTO(buscarEntidad(id));
    }

    @Transactional
    public TalentoCelulaResponse agregar(TalentoCelulaRequest dto) {
        TalentoCelula talentoCelula = new TalentoCelula();
        aplicarCampos(talentoCelula, dto);

        return toDTO(talentoCelulaRepository.save(talentoCelula));
    }

    @Transactional
    public TalentoCelulaResponse actualizar(Long id, TalentoCelulaRequest dto) {
        TalentoCelula talentoCelula = buscarEntidad(id);
        aplicarCampos(talentoCelula, dto);

        return toDTO(talentoCelulaRepository.save(talentoCelula));
    }

    @Transactional
    public void eliminar(Long id) {
        if (!talentoCelulaRepository.existsById(id)) {
            throw new RuntimeException("No se puede eliminar. Registro talento-célula no encontrado con ID: " + id);
        }
        talentoCelulaRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<CelulaConteoDTO> obtenerConteo() {
        return talentoCelulaRepository.obtenerConteoPorTodasLasCelulas();
    }

    @Transactional(readOnly = true)
    public List<TalentoCelulaResponse> obtenerPorCelula(Long idCelula) {
        return talentoCelulaRepository.findByCelulaIdCelula(idCelula).stream()
                .map(this::toDTO)
                .toList();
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
            throw new IllegalArgumentException(
                    "El talento ya está asignado a la célula \"" + celula.getNombre() + "\".");
        }
    }

    private void validarCantidadTalentos(Celula celula, Long idActual) {
        long asignados = talentoCelulaRepository.findByCelulaIdCelula(celula.getId_celula()).stream()
                .filter(talentoCelula -> idActual == null || !idActual.equals(talentoCelula.getId()))
                .count();

        if (asignados + 1 > celula.getTalentoRequerido()) {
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
