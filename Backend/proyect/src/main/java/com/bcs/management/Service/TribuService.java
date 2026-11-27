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

import lombok.extern.slf4j.Slf4j;

@Slf4j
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
        log.debug("Consultando todas las tribus");
        List<TribuResponse> tribus = repository.findAll().stream()
                .map(this::toDTO)
                .toList();
        log.debug("Tribus encontradas: {}", tribus.size());
        return tribus;
    }

    @Transactional(readOnly = true)
    public TribuResponse getTribuById(Long id) {
        log.debug("Consultando tribu con ID: {}", id);
        return toDTO(buscarEntidad(id));
    }

    @Transactional
    public TribuResponse guardar(TribuRequest dto) {
        log.debug("Creando tribu con código: {}", dto.Codigo());
        if (repository.existsByCodigo(dto.Codigo())) {
            log.warn("No se puede crear la tribu: el código {} ya existe", dto.Codigo());
            throw new ReglaNegocioException("Ya existe una tribu con el código: " + dto.Codigo());
        }

        Tribu tribu = dto.toEntity();

        tribu.setLider(resolverLider(dto.id_lider()));
        tribu.setCodigo(dto.Codigo());
        Tribu tribuGuardada = repository.save(tribu);
        log.info("Tribu creada con ID: {} y código: {}",
                tribuGuardada.getId_tribu(), tribuGuardada.getCodigo());
        return toDTO(tribuGuardada);
    }

    @Transactional
    public TribuResponse actualizarTribu(Long id, TribuRequest dto) {
        log.debug("Actualizando tribu con ID: {}", id);
        Tribu tribu = buscarEntidad(id);
        if (repository.existsByCodigoEnOtraTribu(dto.Codigo(), id)) {
            log.warn("No se puede actualizar la tribu {}: el código {} ya está en uso", id, dto.Codigo());
            throw new ReglaNegocioException("Ya existe una tribu con el código: " + dto.Codigo());
        }
        tribu.setNombre(dto.nombre());
        tribu.setLider(resolverLider(dto.id_lider()));
        tribu.setCodigo(dto.Codigo());
        Tribu tribuActualizada = repository.save(tribu);
        log.info("Tribu actualizada con ID: {} y código: {}",
                tribuActualizada.getId_tribu(), tribuActualizada.getCodigo());
        return toDTO(tribuActualizada);
    }

    @Transactional
    public void eliminarTribu(long id) {
        log.debug("Eliminando tribu con ID: {}", id);
        Tribu tribu = buscarEntidad(id);
        if (celulaRepository.contarPorTribu(id) > 0) {
            log.warn("No se puede desactivar la tribu {} porque tiene células activas", id);
            throw new ReglaNegocioException(
                    "No se puede desactivar la tribu \"" + tribu.getNombre()
                            + "\" porque tiene células activas.");
        }
        repository.delete(tribu);
        log.info("Tribu desactivada con ID: {} y nombre: {}", id, tribu.getNombre());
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
