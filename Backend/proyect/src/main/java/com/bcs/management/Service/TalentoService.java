package com.bcs.management.Service;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bcs.management.DTO.Talento.OcupacionTalentoProjection;
import com.bcs.management.DTO.Talento.TalentoFiltro;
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
    private final TribuRepository tribuRepository;
    private final CelulaRepository celulaRepository;
    private final IniciativaRepository iniciativaRepository;

    public TalentoService(TalentoRepository talentoRepository,
                          TribuRepository tribuRepository,
                          CelulaRepository celulaRepository,
                          IniciativaRepository iniciativaRepository) {
        this.talentoRepository = talentoRepository;
        this.tribuRepository = tribuRepository;
        this.celulaRepository = celulaRepository;
        this.iniciativaRepository = iniciativaRepository;
    }

    @Transactional(readOnly = true)
    public List<TalentoResponse> getAllTalentos() {
        log.debug("Consultando todos los talentos");
        List<Talento> entidades = talentoRepository.findAll();
        Map<Long, Double> ocupaciones = cargarOcupaciones(
                entidades.stream().map(Talento::getId).toList());
        List<TalentoResponse> talentos = entidades.stream()
                .map(talento -> toDTO(talento, ocupaciones.getOrDefault(talento.getId(), 0.0)))
                .toList();
        log.debug("Talentos encontrados: {}", talentos.size());
        return talentos;
    }

    @Transactional(readOnly = true)
    public Page<TalentoResponse> getAllTalentos(Pageable pageable) {
        return getAllTalentos(pageable, TalentoFiltro.vacio());
    }

    @Transactional(readOnly = true)
    public Page<TalentoResponse> getAllTalentos(Pageable pageable, TalentoFiltro filtro) {
        Pageable pageableSeguro = PaginacionSegura.limitar(pageable);
        TalentoFiltro filtroNormalizado = normalizarFiltro(filtro);
        log.debug("Consultando talentos paginados: página {}, tamaño {}, orden {}, filtros {}",
                pageableSeguro.getPageNumber(), pageableSeguro.getPageSize(),
                pageableSeguro.getSort(), filtroNormalizado);
        return talentoRepository.buscarPaginado(filtroNormalizado, LocalDate.now(), pageableSeguro);
    }

    @Transactional(readOnly = true)
    public List<String> listarEmpresas() {
        return talentoRepository.listarEmpresas();
    }

    @Transactional(readOnly = true)
    public Page<TalentoSeguimiento> getAllTalentosorganizados(Pageable pageable) {
        Pageable pageableSeguro = PaginacionSegura.limitar(pageable);
        log.debug("Consultando seguimiento de talentos: página {}, tamaño {}",
                pageableSeguro.getPageNumber(), pageableSeguro.getPageSize());
        List<Talento> entidades = talentoRepository.findAll();
        Map<Long, Double> ocupaciones = cargarOcupaciones(
                entidades.stream().map(Talento::getId).toList());
        List<TalentoSeguimiento> talentos = entidades.stream()
                .map(talento -> toSeguimientoDTO(
                        talento, ocupaciones.getOrDefault(talento.getId(), 0.0)))
                .sorted(comparador(pageableSeguro.getSort()))
                .toList();

        int desde = (int) Math.min(pageableSeguro.getOffset(), talentos.size());
        int hasta = Math.min(desde + pageableSeguro.getPageSize(), talentos.size());

        log.debug("Seguimiento calculado sobre {} talentos", talentos.size());
        return new PageImpl<>(
                talentos.subList(desde, hasta), pageableSeguro, talentos.size());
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
        Talento talento = buscarEntidad(id);
        double ocupacion = cargarOcupaciones(List.of(id)).getOrDefault(id, 0.0);
        return toDTO(talento, ocupacion);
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
        return toDTO(talentoGuardado, 0.0);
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
        double ocupacion = cargarOcupaciones(List.of(id)).getOrDefault(id, 0.0);
        return toDTO(talentoActualizado, ocupacion);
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

    private TalentoFiltro normalizarFiltro(TalentoFiltro filtro) {
        TalentoFiltro origen = filtro != null ? filtro : TalentoFiltro.vacio();
        Double min = validarLimite(origen.ocupacionMin(), "mínima");
        Double max = validarLimite(origen.ocupacionMax(), "máxima");
        if (min != null && max != null && min > max) {
            throw new IllegalArgumentException(
                    "La ocupación mínima no puede ser mayor que la ocupación máxima.");
        }
        return new TalentoFiltro(
                limpiarTexto(origen.q()),
                limpiarTexto(origen.empresa()),
                limpiarTexto(origen.cargo()),
                limpiarTexto(origen.rol()),
                min,
                max);
    }

    private Double validarLimite(Double valor, String etiqueta) {
        if (valor == null) {
            return null;
        }
        if (valor.isNaN() || valor.isInfinite() || valor < 0) {
            throw new IllegalArgumentException(
                    "La ocupación " + etiqueta + " debe ser un número mayor o igual a 0.");
        }
        return valor;
    }

    private String limpiarTexto(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        return valor.trim();
    }

    private void aplicarCampos(Talento talento, TalentoRequest dto) {
        talento.setNombre(dto.nombre());
        talento.setEmpresa(dto.empresa());
        talento.setCelular(dto.celular());
        talento.setCargo(dto.cargo());
        talento.setRol(dto.rol());
    }

    private Map<Long, Double> cargarOcupaciones(Collection<Long> ids) {
        List<Long> idsDistintos = ids.stream()
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (idsDistintos.isEmpty()) {
            return Map.of();
        }

        Map<Long, Double> ocupaciones = new HashMap<>();
        for (OcupacionTalentoProjection proyeccion
                : talentoRepository.calcularOcupaciones(idsDistintos, LocalDate.now())) {
            ocupaciones.put(proyeccion.getIdTalento(),
                    proyeccion.getOcupacion() != null ? proyeccion.getOcupacion() : 0.0);
        }
        return ocupaciones;
    }

    private TalentoSeguimiento toSeguimientoDTO(Talento talento, double ocupacion) {
        return new TalentoSeguimiento(
                talento.getId(),
                talento.getUsuario(),
                ocupacion,
                talento.getCargo(),
                talento.getRol()
        );
    }

    private TalentoResponse toDTO(Talento talento, double ocupacion) {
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
