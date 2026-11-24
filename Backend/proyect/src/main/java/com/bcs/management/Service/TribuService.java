package com.bcs.management.Service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bcs.management.DTO.Tribu.TribuRequest;
import com.bcs.management.DTO.Tribu.TribuResponse;
import com.bcs.management.Entity.Talento;
import com.bcs.management.Entity.Tribu;
import com.bcs.management.Exceptions.ReglaNegocioException;
import com.bcs.management.Repository.CelulaRepository;
import com.bcs.management.Repository.TalentoRepository;
import com.bcs.management.Repository.TribuRepository;

@Service
public class TribuService {

    private final TribuRepository repository;
    private final TalentoRepository talentoRepository;
    private final CelulaRepository celulaRepository;

    public TribuService(TribuRepository repository,
                        TalentoRepository talentoRepository,
                        CelulaRepository celulaRepository) {
        this.repository = repository;
        this.talentoRepository = talentoRepository;
        this.celulaRepository = celulaRepository;
    }

    @Transactional(readOnly = true)
    public List<TribuResponse> getAllTribus() {
        return repository.findAll().stream()
                .map(this::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public TribuResponse getTribuById(Long id) {
        return toDTO(buscarEntidad(id));
    }

    @Transactional
    public TribuResponse guardar(TribuRequest dto) {
        if (repository.existsByCodigo(dto.Codigo())) {
            throw new ReglaNegocioException("Ya existe una tribu con el código: " + dto.Codigo());
        }

        Tribu tribu = dto.toEntity();

        tribu.setLider(resolverLider(dto.id_lider()));
        tribu.setCodigo(dto.Codigo());
        Tribu tribuGuardada = repository.save(tribu);
        return toDTO(tribuGuardada);
    }

    @Transactional
    public TribuResponse actualizarTribu(Long id, TribuRequest dto) {
        Tribu tribu = buscarEntidad(id);
        if (repository.existsByCodigoEnOtraTribu(dto.Codigo(), id)) {
            throw new ReglaNegocioException("Ya existe una tribu con el código: " + dto.Codigo());
        }
        tribu.setNombre(dto.nombre());
        tribu.setLider(resolverLider(dto.id_lider()));
        tribu.setCodigo(dto.Codigo());
        Tribu tribuActualizada = repository.save(tribu);
        return toDTO(tribuActualizada);
    }

    @Transactional
    public void eliminarTribu(long id) {
        Tribu tribu = buscarEntidad(id);
        if (celulaRepository.contarPorTribu(id) > 0) {
            throw new ReglaNegocioException(
                    "No se puede desactivar la tribu \"" + tribu.getNombre()
                            + "\" porque tiene células activas.");
        }
        repository.delete(tribu);
    }

    private Tribu buscarEntidad(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tribu no encontrada con el ID: " + id));
    }

    private Talento resolverLider(Long idLider) {
        if (idLider == null) {
            return null;
        }
        return talentoRepository.findById(idLider)
                .orElseThrow(() -> new RuntimeException("No se encontró el talento líder con ID: " + idLider));
    }

    private TribuResponse toDTO(Tribu tribu) {
        Long idLider = tribu.getLider() != null ? tribu.getLider().getId() : null;
        return new TribuResponse(
                tribu.getId_tribu(),
                tribu.getNombre(),
                idLider,
                tribu.getCodigo()
        );
    }
}
