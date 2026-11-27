package com.bcs.management.Service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bcs.management.DTO.Especialidad.EspecialidadRequest;
import com.bcs.management.DTO.Especialidad.EspecialidadResponse;
import com.bcs.management.Entity.Especialidad;
import com.bcs.management.Exceptions.ReglaNegocioException;
import com.bcs.management.Repository.EspecialidadRepository;
import com.bcs.management.Repository.TalentoEspecialidadRepository;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class EspecialidadService {

    private final EspecialidadRepository repository;
    private final TalentoEspecialidadRepository talentoEspecialidadRepository;

    public EspecialidadService(EspecialidadRepository repository,
                               TalentoEspecialidadRepository talentoEspecialidadRepository) {
        this.repository = repository;
        this.talentoEspecialidadRepository = talentoEspecialidadRepository;
    }

    @Transactional(readOnly = true)
    public List<EspecialidadResponse> obtenerTodos() {
        log.debug("Consultando todas las especialidades");
        List<EspecialidadResponse> especialidades = repository.findAll().stream()
                .map(this::toDTO)
                .toList();
        log.debug("Especialidades encontradas: {}", especialidades.size());
        return especialidades;
    }

    @Transactional(readOnly = true)
    public EspecialidadResponse obtenerPorId(Long id) {
        log.debug("Consultando especialidad con ID: {}", id);
        return toDTO(buscarEntidad(id));
    }

    @Transactional
    public EspecialidadResponse crear(EspecialidadRequest dto) {
        log.debug("Creando especialidad con nombre: {}", dto.nombre());
        if (repository.existsByNombre(dto.nombre())) {
            log.warn("No se puede crear la especialidad: el nombre {} ya existe", dto.nombre());
            throw new ReglaNegocioException(
                    "Ya existe una especialidad con el nombre: " + dto.nombre());
        }
        Especialidad especialidad = new Especialidad();
        aplicarCampos(especialidad, dto);

        Especialidad especialidadGuardada = repository.save(especialidad);
        log.info("Especialidad creada con ID: {} y nombre: {}",
                especialidadGuardada.getId(), especialidadGuardada.getNombre());
        return toDTO(especialidadGuardada);
    }

    @Transactional
    public EspecialidadResponse actualizar(Long id, EspecialidadRequest dto) {
        log.debug("Actualizando especialidad con ID: {}", id);
        Especialidad especialidad = buscarEntidad(id);
        if (repository.existsByNombreAndIdNot(dto.nombre(), id)) {
            log.warn("No se puede actualizar la especialidad {}: el nombre {} ya existe", id, dto.nombre());
            throw new ReglaNegocioException(
                    "Ya existe una especialidad con el nombre: " + dto.nombre());
        }
        aplicarCampos(especialidad, dto);

        Especialidad especialidadActualizada = repository.save(especialidad);
        log.info("Especialidad actualizada con ID: {} y nombre: {}",
                especialidadActualizada.getId(), especialidadActualizada.getNombre());
        return toDTO(especialidadActualizada);
    }

    @Transactional
    public void eliminar(Long id) {
        log.debug("Eliminando especialidad con ID: {}", id);
        Especialidad especialidad = buscarEntidad(id);
        if (talentoEspecialidadRepository.contarPorEspecialidad(id) > 0) {
            log.warn("No se puede eliminar la especialidad {}: tiene talentos asociados", id);
            throw new ReglaNegocioException(
                    "No se puede eliminar la especialidad \"" + especialidad.getNombre()
                            + "\" porque tiene talentos asociados.");
        }
        repository.delete(especialidad);
        log.info("Especialidad eliminada con ID: {} y nombre: {}", id, especialidad.getNombre());
    }

    private Especialidad buscarEntidad(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Especialidad no encontrada con el ID: " + id));
    }

    private void aplicarCampos(Especialidad especialidad, EspecialidadRequest dto) {
        especialidad.setNombre(dto.nombre());
        especialidad.setArea(dto.area());
    }

    private EspecialidadResponse toDTO(Especialidad especialidad) {
        return new EspecialidadResponse(
                especialidad.getId(),
                especialidad.getNombre(),
                especialidad.getArea()
        );
    }
}
