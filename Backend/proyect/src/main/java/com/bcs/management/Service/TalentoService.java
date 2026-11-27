package com.bcs.management.Service;

import java.util.Comparator;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bcs.management.DTO.Talento.TalentoRequest;
import com.bcs.management.DTO.Talento.TalentoResponse;
import com.bcs.management.DTO.Talento.TalentoSeguimiento;
import com.bcs.management.Entity.Talento;
import com.bcs.management.Exceptions.ReglaNegocioException;
import com.bcs.management.Repository.CelulaRepository;
import com.bcs.management.Repository.IniciativaRepository;
import com.bcs.management.Repository.TalentoRepository;
import com.bcs.management.Repository.TribuRepository;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class TalentoService {

    private final TalentoRepository talentoRepository;
    private final DetalleService detalleService;
    private final TribuRepository tribuRepository;
    private final CelulaRepository celulaRepository;
    private final IniciativaRepository iniciativaRepository;

    public TalentoService(TalentoRepository talentoRepository,
                          DetalleService detalleService,
                          TribuRepository tribuRepository,
                          CelulaRepository celulaRepository,
                          IniciativaRepository iniciativaRepository) {
        this.talentoRepository = talentoRepository;
        this.detalleService = detalleService;
        this.tribuRepository = tribuRepository;
        this.celulaRepository = celulaRepository;
        this.iniciativaRepository = iniciativaRepository;
    }

    @Transactional(readOnly = true)
    public List<TalentoResponse> getAllTalentos() {
        log.debug("Consultando todos los talentos");
        List<TalentoResponse> talentos = talentoRepository.findAll().stream()
                .map(this::toDTO)
                .toList();
        log.debug("Talentos encontrados: {}", talentos.size());
        return talentos;
    }

    @Transactional(readOnly = true)
    public Page<TalentoResponse> getAllTalentos(Pageable pageable) {
        log.debug("Consultando talentos paginados: página {}, tamaño {}, orden {}",
                pageable.getPageNumber(), pageable.getPageSize(), pageable.getSort());
        return talentoRepository.findAll(pageable)
                .map(this::toDTO);
    }

    @Transactional(readOnly = true)
    public Page<TalentoSeguimiento> getAllTalentosorganizados(Pageable pageable) {
        log.debug("Consultando seguimiento de talentos: página {}, tamaño {}",
                pageable.getPageNumber(), pageable.getPageSize());
        List<TalentoSeguimiento> talentos = talentoRepository.findAll().stream()
                .map(this::toSeguimientoDTO)
                .sorted(comparador(pageable.getSort()))
                .toList();

        int desde = (int) Math.min(pageable.getOffset(), talentos.size());
        int hasta = Math.min(desde + pageable.getPageSize(), talentos.size());

        log.debug("Seguimiento calculado sobre {} talentos", talentos.size());
        return new PageImpl<>(talentos.subList(desde, hasta), pageable, talentos.size());
    }

    private Comparator<TalentoSeguimiento> comparador(Sort sort) {
        Comparator<TalentoSeguimiento> comparador = null;

        for (Sort.Order orden : sort) {
            Comparator<TalentoSeguimiento> actual = switch (orden.getProperty()) {
                case "id" -> Comparator.comparing(TalentoSeguimiento::id,
                        Comparator.nullsLast(Long::compareTo));
                case "usuario" -> Comparator.comparing(TalentoSeguimiento::usuario,
                        Comparator.nullsLast(String::compareToIgnoreCase));
                case "cargo" -> Comparator.comparing(TalentoSeguimiento::cargo,
                        Comparator.nullsLast(String::compareToIgnoreCase));
                case "rol" -> Comparator.comparing(TalentoSeguimiento::rol,
                        Comparator.nullsLast(String::compareToIgnoreCase));
                default -> Comparator.comparing(TalentoSeguimiento::ocupacion);
            };

            if (orden.isDescending()) {
                actual = actual.reversed();
            }

            comparador = comparador == null ? actual : comparador.thenComparing(actual);
        }

        return comparador != null
                ? comparador
                : Comparator.comparing(TalentoSeguimiento::ocupacion).reversed();
    }

    @Transactional(readOnly = true)
    public TalentoResponse getTalentoById(Long id) {
        log.debug("Consultando talento con ID: {}", id);
        return toDTO(buscarEntidad(id));
    }

    @Transactional
    public TalentoResponse saveTalento(TalentoRequest dto) {
        log.debug("Creando talento con usuario: {}", dto.usuario());
        if (dto.usuario() == null || dto.usuario().isBlank()) {
            log.warn("No se puede crear el talento: el usuario es obligatorio");
            throw new ReglaNegocioException("El usuario del talento es obligatorio.");
        }
        if (talentoRepository.existsByUsuario(dto.usuario())) {
            log.warn("No se puede crear el talento: el usuario {} ya existe", dto.usuario());
            throw new ReglaNegocioException("Ya existe un talento con el usuario: " + dto.usuario());
        }

        Talento talento = new Talento();
        talento.setUsuario(dto.usuario());
        aplicarCampos(talento, dto);
        talento.setOcupacion(0.0);
        Talento talentoGuardado = talentoRepository.save(talento);
        log.info("Talento creado con ID: {} y usuario: {}",
                talentoGuardado.getId(), talentoGuardado.getUsuario());
        return toDTO(talentoGuardado);
    }

    @Transactional
    public TalentoResponse updateTalento(Long id, TalentoRequest dto) {
        log.debug("Actualizando talento con ID: {}", id);
        Talento talento = buscarEntidad(id);
        if (dto.usuario() == null || dto.usuario().isBlank()) {
            log.warn("No se puede actualizar el talento {}: el usuario es obligatorio", id);
            throw new ReglaNegocioException("El usuario del talento es obligatorio.");
        }
        if (talentoRepository.existsByUsuarioEnOtroTalento(dto.usuario(), id)) {
            log.warn("No se puede actualizar el talento {}: el usuario {} ya existe", id, dto.usuario());
            throw new ReglaNegocioException("Ya existe un talento con el usuario: " + dto.usuario());
        }
        aplicarCampos(talento, dto);

        Talento talentoActualizado = talentoRepository.save(talento);
        log.info("Talento actualizado con ID: {} y usuario: {}",
                talentoActualizado.getId(), talentoActualizado.getUsuario());
        return toDTO(talentoActualizado);
    }

    @Transactional
    public void deleteTalento(Long id) {
        log.debug("Eliminando talento con ID: {}", id);
        Talento talento = buscarEntidad(id);
        validarReferenciasActivas(talento);
        talentoRepository.delete(talento);
        log.info("Talento desactivado con ID: {} y usuario: {}", id, talento.getUsuario());
    }

    private void validarReferenciasActivas(Talento talento) {
        Long id = talento.getId();

        if (tribuRepository.contarPorLider(id) > 0) {
            log.warn("No se puede desactivar el talento {}: es líder de una tribu activa", id);
            throw new ReglaNegocioException(
                    "No se puede desactivar el talento \"" + talento.getNombre()
                            + "\" porque es líder de una tribu activa.");
        }
        if (celulaRepository.contarPorLider(id) > 0) {
            log.warn("No se puede desactivar el talento {}: es líder de una célula activa", id);
            throw new ReglaNegocioException(
                    "No se puede desactivar el talento \"" + talento.getNombre()
                            + "\" porque es líder de una célula activa.");
        }
        if (iniciativaRepository.contarPorTalento(id) > 0) {
            log.warn("No se puede desactivar el talento {}: es líder de una iniciativa activa", id);
            throw new ReglaNegocioException(
                    "No se puede desactivar el talento \"" + talento.getNombre()
                            + "\" porque es líder de una iniciativa activa.");
        }
    }

    private Talento buscarEntidad(Long id) {
        return talentoRepository.findById(id)
                .orElseThrow(() -> new ReglaNegocioException("Talento no encontrado con el ID: " + id));
    }

    private void aplicarCampos(Talento talento, TalentoRequest dto) {
        talento.setNombre(dto.nombre());
        talento.setEmpresa(dto.empresa());
        talento.setCelular(dto.celular());
        talento.setCargo(dto.cargo());
        talento.setRol(dto.rol());
    }

    private TalentoSeguimiento toSeguimientoDTO(Talento talento) {
        double ocupacion = detalleService.calcularOcupacion(talento.getId());
        return new TalentoSeguimiento(
                talento.getId(),
                talento.getUsuario(),
                ocupacion,
                talento.getCargo(),
                talento.getRol()
        );
    }

    private TalentoResponse toDTO(Talento talento) {
        double ocupacion = detalleService.calcularOcupacion(talento.getId());
        return new TalentoResponse(
                talento.getId(),
                talento.getUsuario(),
                talento.getNombre(),
                talento.getEmpresa(),
                talento.getCelular(),
                ocupacion,
                talento.getCargo(),
                talento.getRol()
        );
    }
}
