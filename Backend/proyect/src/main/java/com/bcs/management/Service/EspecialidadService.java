package com.bcs.management.Service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bcs.management.DTO.EspecialidadDTO;
import com.bcs.management.DTO.EspecialidadResponseDTO;
import com.bcs.management.Entity.Especialidad;
import com.bcs.management.Repository.EspecialidadRepository;

@Service
public class EspecialidadService {

    private final EspecialidadRepository repository;

    public EspecialidadService(EspecialidadRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<EspecialidadResponseDTO> obtenerTodos() {
        return repository.findAll().stream()
                .map(this::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public EspecialidadResponseDTO obtenerPorId(Long id) {
        return toDTO(buscarEntidad(id));
    }

    @Transactional
    public EspecialidadResponseDTO crear(EspecialidadDTO dto) {
        Especialidad especialidad = new Especialidad();
        aplicarCampos(especialidad, dto);

        return toDTO(repository.save(especialidad));
    }

    @Transactional
    public EspecialidadResponseDTO actualizar(Long id, EspecialidadDTO dto) {
        Especialidad especialidad = buscarEntidad(id);
        aplicarCampos(especialidad, dto);

        return toDTO(repository.save(especialidad));
    }

    @Transactional
    public void eliminar(Long id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("No se puede eliminar. Especialidad no encontrada con ID: " + id);
        }
        repository.deleteById(id);
    }

    private Especialidad buscarEntidad(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Especialidad no encontrada con el ID: " + id));
    }

    private void aplicarCampos(Especialidad especialidad, EspecialidadDTO dto) {
        especialidad.setNombre(dto.nombre());
        especialidad.setArea(dto.area());
    }

    private EspecialidadResponseDTO toDTO(Especialidad especialidad) {
        return new EspecialidadResponseDTO(
                especialidad.getId(),
                especialidad.getNombre(),
                especialidad.getArea()
        );
    }
}
