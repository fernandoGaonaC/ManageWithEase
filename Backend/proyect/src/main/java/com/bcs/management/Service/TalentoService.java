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
        return talentoRepository.findAll().stream()
                .map(this::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<TalentoResponse> getAllTalentos(Pageable pageable) {
        return talentoRepository.findAll(pageable)
                .map(this::toDTO);
    }

    @Transactional(readOnly = true)
    public Page<TalentoSeguimiento> getAllTalentosorganizados(Pageable pageable) {
        List<TalentoSeguimiento> talentos = talentoRepository.findAll().stream()
                .map(this::toSeguimientoDTO)
                .sorted(comparador(pageable.getSort()))
                .toList();

        int desde = (int) Math.min(pageable.getOffset(), talentos.size());
        int hasta = Math.min(desde + pageable.getPageSize(), talentos.size());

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
        return toDTO(buscarEntidad(id));
    }

    @Transactional
    public TalentoResponse saveTalento(TalentoRequest dto) {
        if (dto.usuario() == null || dto.usuario().isBlank()) {
            throw new ReglaNegocioException("El usuario del talento es obligatorio.");
        }
        if (talentoRepository.existsByUsuario(dto.usuario())) {
            throw new ReglaNegocioException("Ya existe un talento con el usuario: " + dto.usuario());
        }

        Talento talento = new Talento();
        talento.setUsuario(dto.usuario());
        aplicarCampos(talento, dto);
        talento.setOcupacion(0.0);
        log.info("Guardando talento: {}", dto.usuario());
        return toDTO(talentoRepository.save(talento));
    }

    @Transactional
    public TalentoResponse updateTalento(Long id, TalentoRequest dto) {
        Talento talento = buscarEntidad(id);
        if (dto.usuario() == null || dto.usuario().isBlank()) {
            throw new ReglaNegocioException("El usuario del talento es obligatorio.");
        }
        if (talentoRepository.existsByUsuarioEnOtroTalento(dto.usuario(), id)) {
            throw new ReglaNegocioException("Ya existe un talento con el usuario: " + dto.usuario());
        }
        aplicarCampos(talento, dto);

        log.info("Actualizando talento: {}", dto.usuario());
        return toDTO(talentoRepository.save(talento));
    }

    @Transactional
    public void deleteTalento(Long id) {
        Talento talento = buscarEntidad(id);
        validarReferenciasActivas(talento);
        log.info("Eliminando talento: {}", talento.getUsuario());
        talentoRepository.delete(talento);
    }

    private void validarReferenciasActivas(Talento talento) {
        Long id = talento.getId();

        if (tribuRepository.contarPorLider(id) > 0) {
            throw new ReglaNegocioException(
                    "No se puede desactivar el talento \"" + talento.getNombre()
                            + "\" porque es líder de una tribu activa.");
        }
        if (celulaRepository.contarPorLider(id) > 0) {
            throw new ReglaNegocioException(
                    "No se puede desactivar el talento \"" + talento.getNombre()
                            + "\" porque es líder de una célula activa.");
        }
        if (iniciativaRepository.contarPorTalento(id) > 0) {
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
