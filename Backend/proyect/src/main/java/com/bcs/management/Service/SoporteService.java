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
        return repositorio.findAll().stream()
                .map(this::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public SoporteResponse getSoporteById(Long id) {
        return toDTO(buscarEntidad(id));
    }

    @Transactional
    public SoporteResponse createSoporte(SoporteRequest dto) {
        Soporte soporte = new Soporte();
        aplicarCampos(soporte, dto, null);

        return toDTO(repositorio.save(soporte));
    }

    @Transactional
    public SoporteResponse updateSoporte(Long id, SoporteRequest dto) {
        Soporte soporte = buscarEntidad(id);
        aplicarCampos(soporte, dto, id);

        return toDTO(repositorio.save(soporte));
    }

    @Transactional
    public void deleteSoporte(Long id) {
        if (!repositorio.existsById(id)) {
            throw new RuntimeException("No se puede eliminar. Soporte no encontrado con ID: " + id);
        }
        repositorio.deleteById(id);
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
            throw new IllegalArgumentException("Las fechas de inicio y fin del soporte son obligatorias.");
        }
        if (fin.isBefore(inicio)) {
            throw new IllegalArgumentException("La fecha de fin no puede ser anterior a la fecha de inicio.");
        }

        long solapamientos = repositorio.contarSolapamientos(dto.id_talento(), inicio, fin, idExcluir);
        if (solapamientos > 0) {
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
