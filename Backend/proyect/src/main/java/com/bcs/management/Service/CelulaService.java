package com.bcs.management.Service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.JpaSort;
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

import lombok.extern.slf4j.Slf4j;

@Slf4j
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
        log.debug("Consultando todas las células");
        List<CelulaResponse> celulas = repository.findAll().stream()
                .map(this::toDTO)
                .toList();
        log.debug("Células encontradas: {}", celulas.size());
        return celulas;
    }

    @Transactional(readOnly = true)
    public Page<CelulaResponse> getAllCelulas(Pageable pageable) {
        log.debug("Consultando células paginadas: página {}, tamaño {}, orden {}",
                pageable.getPageNumber(), pageable.getPageSize(), pageable.getSort());
        return repository.findAll(ordenSeguro(pageable))
                .map(this::toDTO);
    }

    /*
     * Spring Data interpreta el guion bajo de "id_celula" como separador de
     * propiedades (id.celula), lo que rompe el ordenamiento paginado. JpaSort
     * unsafe conserva el nombre real del atributo de la entidad.
     */
    private Pageable ordenSeguro(Pageable pageable) {
        Sort sort = pageable.getSort();
        if (sort.stream().noneMatch(order -> order.getProperty().contains("_"))) {
            return pageable;
        }

        JpaSort jpaSort = null;
        for (Sort.Order order : sort) {
            jpaSort = jpaSort == null
                    ? JpaSort.unsafe(order.getDirection(), order.getProperty())
                    : jpaSort.andUnsafe(order.getDirection(), order.getProperty());
        }

        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), jpaSort);
    }

    @Transactional(readOnly = true)
    public CelulaResponse getCelulaById(Long id) {
        log.debug("Consultando célula con ID: {}", id);
        return toDTO(buscarEntidad(id));
    }

    @Transactional
    public CelulaResponse guardar(CelulaRequest dto) {
        log.debug("Creando célula con nombre: {} en la tribu {}", dto.nombre(), dto.id_tribu());
        Celula celula = new Celula();
        celula.setNombre(dto.nombre());
        celula.setTribu(resolverTribu(dto.id_tribu()));
        celula.setId_Lider(resolverLider(dto.id_lider()));
        celula.setTalentoRequerido(dto.talento_requerido());

        Celula celulaGuardada = repository.save(celula);
        log.info("Célula creada con ID: {} y nombre: {}",
                celulaGuardada.getId_celula(), celulaGuardada.getNombre());
        return toDTO(celulaGuardada);
    }

    @Transactional
    public CelulaResponse actualizar(Long id, CelulaRequest dto) {
        log.debug("Actualizando célula con ID: {}", id);
        Celula celula = buscarEntidad(id);
        celula.setNombre(dto.nombre());
        celula.setTribu(resolverTribu(dto.id_tribu()));
        celula.setId_Lider(resolverLider(dto.id_lider()));
        celula.setTalentoRequerido(dto.talento_requerido());

        Celula celulaActualizada = repository.save(celula);
        log.info("Célula actualizada con ID: {} y nombre: {}",
                celulaActualizada.getId_celula(), celulaActualizada.getNombre());
        return toDTO(celulaActualizada);
    }

    @Transactional
    public void eliminarCelula(long id) {
        log.debug("Eliminando célula con ID: {}", id);
        Celula celula = buscarEntidad(id);
        if (iniciativaRepository.contarPorCelula(id) > 0) {
            log.warn("No se puede desactivar la célula {} porque tiene iniciativas activas", id);
            throw new ReglaNegocioException(
                    "No se puede desactivar la célula \"" + celula.getNombre()
                            + "\" porque tiene iniciativas activas.");
        }
        repository.delete(celula);
        log.info("Célula desactivada con ID: {} y nombre: {}", id, celula.getNombre());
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
