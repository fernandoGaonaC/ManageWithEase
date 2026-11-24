package com.bcs.management.Service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bcs.management.DTO.Celula.CelulaRequest;
import com.bcs.management.DTO.Celula.CelulaResponse;
import com.bcs.management.Entity.Celula;
import com.bcs.management.Entity.Talento;
import com.bcs.management.Entity.Tribu;
import com.bcs.management.Exceptions.ReglaNegocioException;
import com.bcs.management.Repository.CelulaRepository;
import com.bcs.management.Repository.IniciativaRepository;
import com.bcs.management.Repository.TalentoRepository;
import com.bcs.management.Repository.TribuRepository;

@Service
public class CelulaService {

    private final CelulaRepository repository;
    private final TribuRepository tribuRepository;
    private final TalentoRepository talentoRepository;
    private final IniciativaRepository iniciativaRepository;

    public CelulaService(CelulaRepository repository,
                         TribuRepository tribuRepository,
                         TalentoRepository talentoRepository,
                         IniciativaRepository iniciativaRepository) {
        this.repository = repository;
        this.tribuRepository = tribuRepository;
        this.talentoRepository = talentoRepository;
        this.iniciativaRepository = iniciativaRepository;
    }

    @Transactional(readOnly = true)
    public List<CelulaResponse> getAllCelulas() {
        return repository.findAll().stream()
                .map(this::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<CelulaResponse> getAllCelulas(Pageable pageable) {
        return repository.findAll(pageable)
                .map(this::toDTO);
    }

    @Transactional(readOnly = true)
    public CelulaResponse getCelulaById(Long id) {
        return toDTO(buscarEntidad(id));
    }

    @Transactional
    public CelulaResponse guardar(CelulaRequest dto) {
        Celula celula = new Celula();
        celula.setNombre(dto.nombre());
        celula.setTribu(resolverTribu(dto.id_tribu()));
        celula.setId_Lider(resolverLider(dto.id_lider()));
        celula.setTalentoRequerido(dto.talento_requerido());

        return toDTO(repository.save(celula));
    }

    @Transactional
    public CelulaResponse actualizar(Long id, CelulaRequest dto) {
        Celula celula = buscarEntidad(id);
        celula.setNombre(dto.nombre());
        celula.setTribu(resolverTribu(dto.id_tribu()));
        celula.setId_Lider(resolverLider(dto.id_lider()));
        celula.setTalentoRequerido(dto.talento_requerido());

        return toDTO(repository.save(celula));
    }

    @Transactional
    public void eliminarCelula(long id) {
        Celula celula = buscarEntidad(id);
        if (iniciativaRepository.contarPorCelula(id) > 0) {
            throw new ReglaNegocioException(
                    "No se puede desactivar la célula \"" + celula.getNombre()
                            + "\" porque tiene iniciativas activas.");
        }
        repository.delete(celula);
    }

    private Celula buscarEntidad(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Célula no encontrada con ID: " + id));
    }

    private Tribu resolverTribu(long idTribu) {
        return tribuRepository.findById(idTribu)
                .orElseThrow(() -> new RuntimeException("No se encontró la Tribu con ID: " + idTribu));
    }

    private Talento resolverLider(Long idLider) {
        if (idLider == null) {
            return null;
        }
        return talentoRepository.findById(idLider)
                .orElseThrow(() -> new RuntimeException("No se encontró el talento líder con ID: " + idLider));
    }

    private CelulaResponse toDTO(Celula celula) {
        Long idLider = celula.getId_Lider() != null ? celula.getId_Lider().getId() : null;
        return new CelulaResponse(
                celula.getId_celula(),
                celula.getNombre(),
                idLider,
                celula.getTribu().getId_tribu(),
                celula.getTalentoRequerido()
        );
    }
}
