package com.bcs.management.Service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bcs.management.DTO.Soporte.SoporteRequest;
import com.bcs.management.DTO.Soporte.SoporteResponse;
import com.bcs.management.Entity.Soporte;
import com.bcs.management.Entity.Talento;
import com.bcs.management.Repository.SoporteRepository;
import com.bcs.management.Repository.TalentoRepository;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class SoporteService {

    private final SoporteRepository repositorio;
    private final TalentoRepository talentoRepository;

    public SoporteService(SoporteRepository repositorio, TalentoRepository talentoRepository) {
        this.repositorio = repositorio;
        this.talentoRepository = talentoRepository;
    }

    @Transactional(readOnly = true)
    public List<SoporteResponse> getAllSoporte() {
        log.debug("Consultando todos los soportes");
        List<SoporteResponse> soportes = repositorio.findAll().stream()
                .map(this::toDTO)
                .toList();
        log.debug("Soportes encontrados: {}", soportes.size());
        return soportes;
    }

    @Transactional(readOnly = true)
    public SoporteResponse getSoporteById(Long id) {
        log.debug("Consultando soporte con ID: {}", id);
        return toDTO(buscarEntidad(id));
    }

    @Transactional
    public SoporteResponse createSoporte(SoporteRequest dto) {
        log.debug("Creando soporte para el talento {} entre {} y {}",
                dto.id_talento(), dto.fecha_inicio(), dto.fecha_fin());
        Soporte soporte = new Soporte();
        aplicarCampos(soporte, dto, null);

        Soporte soporteGuardado = repositorio.save(soporte);
        log.info("Soporte creado con ID: {} para el talento {}",
                soporteGuardado.getId_soporte(), dto.id_talento());
        return toDTO(soporteGuardado);
    }

    @Transactional
    public SoporteResponse updateSoporte(Long id, SoporteRequest dto) {
        log.debug("Actualizando soporte con ID: {}", id);
        Soporte soporte = buscarEntidad(id);
        aplicarCampos(soporte, dto, id);

        Soporte soporteActualizado = repositorio.save(soporte);
        log.info("Soporte actualizado con ID: {} para el talento {}",
                soporteActualizado.getId_soporte(), dto.id_talento());
        return toDTO(soporteActualizado);
    }

    @Transactional
    public void deleteSoporte(Long id) {
        log.debug("Eliminando soporte con ID: {}", id);
        if (!repositorio.existsById(id)) {
            log.warn("No se puede eliminar el soporte {}: no existe", id);
            throw new RuntimeException("No se puede eliminar. Soporte no encontrado con ID: " + id);
        }
        repositorio.deleteById(id);
        log.info("Soporte eliminado con ID: {}", id);
    }

    private Soporte buscarEntidad(Long id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new RuntimeException("Soporte no encontrado con el ID: " + id));
    }

    private void aplicarCampos(Soporte soporte, SoporteRequest dto, Long idExcluir) {
        Talento talento = talentoRepository.findById(dto.id_talento())
                .orElseThrow(() -> new RuntimeException("No se ha encontrado el talento con ID: " + dto.id_talento()));

        validarDisponibilidad(dto, idExcluir);

        soporte.setTalento(talento);
        soporte.setFecha_inicio(dto.fecha_inicio());
        soporte.setFecha_fin(dto.fecha_fin());
    }

    /**
     * Impide registrar dos soportes para el mismo talento cuyos rangos de fechas se solapen.
     * Un soporte ya culminado (fecha_fin anterior al nuevo inicio) no bloquea el registro.
     */
    private void validarDisponibilidad(SoporteRequest dto, Long idExcluir) {
        LocalDate inicio = dto.fecha_inicio();
        LocalDate fin = dto.fecha_fin();

        if (inicio == null || fin == null) {
            log.warn("No se puede registrar el soporte del talento {}: fechas incompletas",
                    dto.id_talento());
            throw new IllegalArgumentException("Las fechas de inicio y fin del soporte son obligatorias.");
        }
        if (fin.isBefore(inicio)) {
            log.warn("No se puede registrar el soporte del talento {}: fecha fin {} anterior a inicio {}",
                    dto.id_talento(), fin, inicio);
            throw new IllegalArgumentException("La fecha de fin no puede ser anterior a la fecha de inicio.");
        }

        long solapamientos = repositorio.contarSolapamientos(dto.id_talento(), inicio, fin, idExcluir);
        if (solapamientos > 0) {
            log.warn("No se puede registrar el soporte del talento {}: se solapa con {} soporte(s) existente(s)",
                    dto.id_talento(), solapamientos);
            throw new IllegalArgumentException(
                    "El talento ya tiene un soporte asignado en ese rango de fechas. "
                            + "Selecciona fechas posteriores a la culminación del soporte existente.");
        }
    }

    private SoporteResponse toDTO(Soporte soporte) {
        return new SoporteResponse(
                soporte.getId_soporte(),
                soporte.getFecha_inicio(),
                soporte.getFecha_fin(),
                soporte.getTalento().getId()
        );
    }
}
