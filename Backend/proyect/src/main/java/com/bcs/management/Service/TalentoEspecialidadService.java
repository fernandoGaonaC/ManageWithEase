package com.bcs.management.Service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bcs.management.DTO.TalentoEspecialidad.TalentoEspecialRequest;
import com.bcs.management.DTO.TalentoEspecialidad.TalentoEspecialResponse;
import com.bcs.management.Entity.Especialidad;
import com.bcs.management.Entity.Talento;
import com.bcs.management.Entity.TalentoEspecialidad;
import com.bcs.management.Repository.EspecialidadRepository;
import com.bcs.management.Repository.TalentoEspecialidadRepository;
import com.bcs.management.Repository.TalentoRepository;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class TalentoEspecialidadService {

    private final TalentoEspecialidadRepository repository;
    private final TalentoRepository talentoRepository;
    private final EspecialidadRepository especialidadRepository;

    public TalentoEspecialidadService(TalentoEspecialidadRepository repository,
                                      TalentoRepository talentoRepository,
                                      EspecialidadRepository especialidadRepository) {
        this.repository = repository;
        this.talentoRepository = talentoRepository;
        this.especialidadRepository = especialidadRepository;
    }

    @Transactional(readOnly = true)
    public List<TalentoEspecialResponse> obtenerTodos() {
        log.debug("Consultando todas las asignaciones talento-especialidad");
        List<TalentoEspecialResponse> asignaciones = repository.findAll().stream()
                .map(this::toDTO)
                .toList();
        log.debug("Asignaciones talento-especialidad encontradas: {}", asignaciones.size());
        return asignaciones;
    }

    @Transactional(readOnly = true)
    public TalentoEspecialResponse obtenerPorId(Long id) {
        log.debug("Consultando asignación talento-especialidad con ID: {}", id);
        return toDTO(buscarEntidad(id));
    }

    @Transactional
    public TalentoEspecialResponse crear(TalentoEspecialRequest dto) {
        log.debug("Asignando la especialidad {} al talento {}", dto.id_especialidad(), dto.id_talento());
        TalentoEspecialidad talentoEspecialidad = new TalentoEspecialidad();
        aplicarCampos(talentoEspecialidad, dto);

        TalentoEspecialidad asignacionGuardada = repository.save(talentoEspecialidad);
        log.info("Especialidad {} asignada al talento {} con ID de asignación {}",
                dto.id_especialidad(), dto.id_talento(), asignacionGuardada.getId());
        return toDTO(asignacionGuardada);
    }

    @Transactional
    public TalentoEspecialResponse actualizar(Long id, TalentoEspecialRequest dto) {
        log.debug("Actualizando asignación talento-especialidad con ID: {}", id);
        TalentoEspecialidad talentoEspecialidad = buscarEntidad(id);
        aplicarCampos(talentoEspecialidad, dto);

        TalentoEspecialidad asignacionActualizada = repository.save(talentoEspecialidad);
        log.info("Asignación talento-especialidad actualizada con ID: {}", asignacionActualizada.getId());
        return toDTO(asignacionActualizada);
    }

    @Transactional
    public void eliminar(Long id) {
        log.debug("Eliminando asignación talento-especialidad con ID: {}", id);
        if (!repository.existsById(id)) {
            log.warn("No se puede eliminar la asignación talento-especialidad {}: no existe", id);
            throw new RuntimeException("No se puede eliminar. Registro talento-especialidad no encontrado con ID: " + id);
        }
        repository.deleteById(id);
        log.info("Asignación talento-especialidad eliminada con ID: {}", id);
    }

    private TalentoEspecialidad buscarEntidad(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Registro talento-especialidad no encontrado con ID: " + id));
    }

    private void aplicarCampos(TalentoEspecialidad talentoEspecialidad, TalentoEspecialRequest dto) {
        Talento talento = talentoRepository.findById(dto.id_talento())
                .orElseThrow(() -> new RuntimeException("No se encontró el talento con ID: " + dto.id_talento()));
        Especialidad especialidad = especialidadRepository.findById(dto.id_especialidad())
                .orElseThrow(() -> new RuntimeException("No se encontró la especialidad con ID: " + dto.id_especialidad()));

        talentoEspecialidad.setTalento(talento);
        talentoEspecialidad.setEspecialidad(especialidad);
    }

    private TalentoEspecialResponse toDTO(TalentoEspecialidad talentoEspecialidad) {
        return new TalentoEspecialResponse(
                talentoEspecialidad.getId(),
                talentoEspecialidad.getTalento().getId(),
                talentoEspecialidad.getEspecialidad().getId()
        );
    }
}
