package com.bcs.management.Service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bcs.management.DTO.TalentoEspecialidadDTO;
import com.bcs.management.DTO.TalentoEspecialidadResponseDTO;
import com.bcs.management.Entity.Especialidad;
import com.bcs.management.Entity.Talento;
import com.bcs.management.Entity.TalentoEspecialidad;
import com.bcs.management.Repository.EspecialidadRepository;
import com.bcs.management.Repository.TalentoEspecialidadRepository;
import com.bcs.management.Repository.TalentoRepository;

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
    public List<TalentoEspecialidadResponseDTO> obtenerTodos() {
        return repository.findAll().stream()
                .map(this::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public TalentoEspecialidadResponseDTO obtenerPorId(Long id) {
        return toDTO(buscarEntidad(id));
    }

    @Transactional
    public TalentoEspecialidadResponseDTO crear(TalentoEspecialidadDTO dto) {
        TalentoEspecialidad talentoEspecialidad = new TalentoEspecialidad();
        aplicarCampos(talentoEspecialidad, dto);

        return toDTO(repository.save(talentoEspecialidad));
    }

    @Transactional
    public TalentoEspecialidadResponseDTO actualizar(Long id, TalentoEspecialidadDTO dto) {
        TalentoEspecialidad talentoEspecialidad = buscarEntidad(id);
        aplicarCampos(talentoEspecialidad, dto);

        return toDTO(repository.save(talentoEspecialidad));
    }

    @Transactional
    public void eliminar(Long id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("No se puede eliminar. Registro talento-especialidad no encontrado con ID: " + id);
        }
        repository.deleteById(id);
    }

    private TalentoEspecialidad buscarEntidad(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Registro talento-especialidad no encontrado con ID: " + id));
    }

    private void aplicarCampos(TalentoEspecialidad talentoEspecialidad, TalentoEspecialidadDTO dto) {
        Talento talento = talentoRepository.findByUsuario(dto.id_talento())
                .orElseThrow(() -> new RuntimeException("No se encontró el talento con usuario: " + dto.id_talento()));
        Especialidad especialidad = especialidadRepository.findById(dto.id_especialidad())
                .orElseThrow(() -> new RuntimeException("No se encontró la especialidad con ID: " + dto.id_especialidad()));

        talentoEspecialidad.setTalento(talento);
        talentoEspecialidad.setEspecialidad(especialidad);
    }

    private TalentoEspecialidadResponseDTO toDTO(TalentoEspecialidad talentoEspecialidad) {
        return new TalentoEspecialidadResponseDTO(
                talentoEspecialidad.getId(),
                talentoEspecialidad.getTalento().getUsuario(),
                talentoEspecialidad.getEspecialidad().getId()
        );
    }
}
