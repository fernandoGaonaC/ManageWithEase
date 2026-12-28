package com.bcs.management.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bcs.management.DTO.Iniciativa.IniciativaFiltro;
import com.bcs.management.DTO.Iniciativa.IniciativaRequest;
import com.bcs.management.DTO.Iniciativa.IniciativaResponse;
import com.bcs.management.Entity.Celula;
import com.bcs.management.Entity.Iniciativa;
import com.bcs.management.Entity.Talento;
import com.bcs.management.Exceptions.ReglaNegocioException;
import com.bcs.management.Repository.CelulaRepository;
import com.bcs.management.Repository.IniciativaRepository;
import com.bcs.management.Repository.TalentoRepository;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class IniciativaService {

    private final IniciativaRepository repository;
    private final CelulaRepository celulaRepository;
    private final TalentoRepository talentoRepository;

    public IniciativaService(IniciativaRepository repository,
                             CelulaRepository celulaRepository,
                             TalentoRepository talentoRepository) {
        this.repository = repository;
        this.celulaRepository = celulaRepository;
        this.talentoRepository = talentoRepository;
    }

    @Transactional(readOnly = true)
    public List<IniciativaResponse> getAllIniciativas() {
        log.debug("Consultando todas las iniciativas");
        List<IniciativaResponse> iniciativas = repository.findAll().stream()
                .peek(this::recalcularPorcentajeProyecto)
                .map(this::toDTO)
                .toList();
        log.debug("Iniciativas encontradas: {}", iniciativas.size());
        return iniciativas;
    }

    @Transactional(readOnly = true)
    public Page<IniciativaResponse> getAllIniciativas(Pageable pageable) {
        return getAllIniciativas(pageable, IniciativaFiltro.vacio());
    }

    @Transactional(readOnly = true)
    public Page<IniciativaResponse> getAllIniciativas(Pageable pageable, IniciativaFiltro filtro) {
        Pageable pageableSeguro = PaginacionSegura.limitar(pageable);
        IniciativaFiltro filtroNormalizado = normalizarFiltro(filtro);
        log.debug("Consultando iniciativas paginadas: página {}, tamaño {}, orden {}, filtros {}",
                pageableSeguro.getPageNumber(), pageableSeguro.getPageSize(),
                pageableSeguro.getSort(), filtroNormalizado);
        return repository.buscarPaginado(filtroNormalizado, LocalDate.now(), pageableSeguro);
    }

    @Transactional(readOnly = true)
    public IniciativaResponse getIniciativaById(long idPlanview) {
        log.debug("Consultando iniciativa con ID Planview: {}", idPlanview);
        return toDTO(buscarEntidad(idPlanview));
    }

    @Transactional
    public IniciativaResponse guardar(IniciativaRequest dto) {
        log.debug("Creando iniciativa con ID Planview: {} y nombre: {}",
                dto.id_planview(), dto.nombre());
        if (repository.existsByPlanview(dto.id_planview())) {
            log.warn("No se puede crear la iniciativa: el ID Planview {} ya existe", dto.id_planview());
            throw new ReglaNegocioException("Ya existe una iniciativa con el ID Planview: " + dto.id_planview());
        }

        Iniciativa iniciativa = new Iniciativa();
        iniciativa.setPlanview(dto.id_planview());
        aplicarCampos(iniciativa, dto);

        Iniciativa iniciativaGuardada = repository.save(iniciativa);
        log.info("Iniciativa creada con ID Planview: {} y nombre: {}",
                iniciativaGuardada.getPlanview(), iniciativaGuardada.getNombre());
        return toDTO(iniciativaGuardada);
    }

    @Transactional
    public IniciativaResponse actualizarIniciativa(long idPlanview, IniciativaRequest dto) {
        log.debug("Actualizando iniciativa con ID Planview: {}", idPlanview);
        Iniciativa iniciativa = buscarEntidad(idPlanview);
        aplicarCampos(iniciativa, dto);

        Iniciativa iniciativaActualizada = repository.save(iniciativa);
        log.info("Iniciativa actualizada con ID Planview: {} y nombre: {}",
                iniciativaActualizada.getPlanview(), iniciativaActualizada.getNombre());
        return toDTO(iniciativaActualizada);
    }

    @Transactional
    public void eliminarIniciativa(long idPlanview) {
        log.debug("Eliminando iniciativa con ID Planview: {}", idPlanview);
        Iniciativa iniciativa = buscarEntidad(idPlanview);
        repository.delete(iniciativa);
        log.info("Iniciativa desactivada con ID Planview: {} y nombre: {}",
                idPlanview, iniciativa.getNombre());
    }

    public double calcularPorcentajeProyecto(Iniciativa iniciativa) {
        return calcularPorcentajeProyecto(iniciativa, LocalDate.now());
    }

    double calcularPorcentajeProyecto(Iniciativa iniciativa, LocalDate hoy) {
        LocalDate inicio = iniciativa.getFecha_inicio();
        LocalDate fin = iniciativa.getFecha_fin();

        if (inicio == null || fin == null) {
            return 0.0;
        }

        long duracion = ChronoUnit.DAYS.between(inicio, fin);
        long transcurridos = ChronoUnit.DAYS.between(inicio, hoy);

        if (duracion <= 0) {
            return transcurridos >= 0 ? 1.0 : 0.0;
        }

        double avance = (double) transcurridos / (double) duracion;
        return Math.max(0.0, Math.min(1.0, avance));
    }

    private void recalcularPorcentajeProyecto(Iniciativa iniciativa) {
        double avance = calcularPorcentajeProyecto(iniciativa);
        iniciativa.setPorcentaje_proyecto(avance);

        if (avance >= 1.0 && !esCompletada(iniciativa.getEstado())) {
            log.debug("Iniciativa {} marcada como Completada por avance del 100%",
                    iniciativa.getPlanview());
            iniciativa.setEstado("Completada");
        }
    }


    public boolean estaCulminada(Iniciativa iniciativa) {
        return estaCulminada(iniciativa, LocalDate.now());
    }

    boolean estaCulminada(Iniciativa iniciativa, LocalDate hoy) {
        if (calcularPorcentajeProyecto(iniciativa, hoy) >= 1.0) {
            return true;
        }
        return esCompletada(iniciativa.getEstado()) || esCompletada(iniciativa.getSeguimiento());
    }

    private boolean esCompletada(String valor) {
        if (valor == null) {
            return false;
        }
        String normalizado = valor.trim().toLowerCase();
        return normalizado.equals("completada") || normalizado.equals("completado");
    }


    private IniciativaFiltro normalizarFiltro(IniciativaFiltro filtro) {
        IniciativaFiltro origen = filtro != null ? filtro : IniciativaFiltro.vacio();
        validarIdPositivo(origen.celula(), "célula");
        validarIdPositivo(origen.lider(), "líder");
        Double min = validarLimiteAvance(origen.avanceMin(), "mínimo");
        Double max = validarLimiteAvance(origen.avanceMax(), "máximo");
        if (min != null && max != null && min > max) {
            throw new IllegalArgumentException(
                    "El avance mínimo no puede ser mayor que el avance máximo.");
        }
        String q = origen.q();
        List<String> estados = origen.estados() == null
                ? null
                : origen.estados().stream()
                        .filter(valor -> valor != null && !valor.isBlank())
                        .map(String::trim)
                        .distinct()
                        .toList();
        if (estados != null && estados.isEmpty()) {
            estados = null;
        }
        return new IniciativaFiltro(
                q == null || q.isBlank() ? null : q.trim(),
                estados,
                origen.celula(),
                origen.lider(),
                min,
                max);
    }

    private Double validarLimiteAvance(Double valor, String etiqueta) {
        if (valor == null) {
            return null;
        }
        if (valor.isNaN() || valor.isInfinite() || valor < 0 || valor > 100) {
            throw new IllegalArgumentException(
                    "El avance " + etiqueta + " debe ser un número entre 0 y 100.");
        }
        return valor;
    }

    private void validarIdPositivo(Long valor, String etiqueta) {
        if (valor != null && valor <= 0) {
            throw new IllegalArgumentException(
                    "El identificador de " + etiqueta + " debe ser un número mayor que 0.");
        }
    }

    private Iniciativa buscarEntidad(long idPlanview) {
        Iniciativa iniciativa = repository.findByPlanview(idPlanview)
                .orElseThrow(() -> new RuntimeException("Iniciativa no encontrada con el ID Planview: " + idPlanview));
        recalcularPorcentajeProyecto(iniciativa);
        return iniciativa;
    }

    private void aplicarCampos(Iniciativa iniciativa, IniciativaRequest dto) {
        iniciativa.setNombre(dto.nombre());
        iniciativa.setEstado(dto.estado());
        iniciativa.setPersonas(dto.personas());
        iniciativa.setCapacidad(dto.capacidad());
        iniciativa.setDescripcion(dto.descripcion());
        iniciativa.setSeguimiento(dto.seguimiento());
        iniciativa.setFecha_inicio(dto.fecha_inicio());
        iniciativa.setFecha_fin(dto.fecha_fin());
        iniciativa.setTalento(resolverTalento(dto.id_talento()));
        iniciativa.setCelula(resolverCelula(dto.id_celula()));
        recalcularPorcentajeProyecto(iniciativa);
    }

    private Talento resolverTalento(Long idTalento) {
        return talentoRepository.findById(idTalento)
                .orElseThrow(() -> new RuntimeException("No se encontró el talento con ID: " + idTalento));
    }

    private Celula resolverCelula(Long idCelula) {
        if (idCelula == null) {
            throw new RuntimeException("El ID de la célula es obligatorio.");
        }
        return celulaRepository.findById(idCelula)
                .orElseThrow(() -> new RuntimeException("No se encontró la célula con ID: " + idCelula));
    }

    private IniciativaResponse toDTO(Iniciativa iniciativa) {
        return new IniciativaResponse(
                iniciativa.getId(),
                iniciativa.getPlanview(),
                iniciativa.getNombre(),
                iniciativa.getEstado(),
                iniciativa.getPersonas(),
                iniciativa.getCapacidad(),
                iniciativa.getPorcentaje_proyecto(),
                iniciativa.getDescripcion(),
                iniciativa.getSeguimiento(),
                iniciativa.getFecha_inicio(),
                iniciativa.getFecha_fin(),
                iniciativa.getTalento().getId(),
                iniciativa.getCelula().getId_celula()
        );
    }
}
