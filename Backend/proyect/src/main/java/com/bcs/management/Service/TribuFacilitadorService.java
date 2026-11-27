package com.bcs.management.Service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bcs.management.DTO.TribuFacilitador.TribuFacilRequest;
import com.bcs.management.DTO.TribuFacilitador.TribuFacilResponse;
import com.bcs.management.Entity.Talento;
import com.bcs.management.Entity.Tribu;
import com.bcs.management.Entity.TribuFacilitadores;
import com.bcs.management.Repository.TalentoRepository;
import com.bcs.management.Repository.TribuFacilitadoresRepository;
import com.bcs.management.Repository.TribuRepository;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class TribuFacilitadorService {

    private final TribuFacilitadoresRepository repository;
    private final TribuRepository tribuRepository;
    private final TalentoRepository talentoRepository;

    public TribuFacilitadorService(TribuFacilitadoresRepository repository,
                                   TribuRepository tribuRepository,
                                   TalentoRepository talentoRepository) {
        this.repository = repository;
        this.tribuRepository = tribuRepository;
        this.talentoRepository = talentoRepository;
    }

    @Transactional(readOnly = true)
    public List<TribuFacilResponse> obtenerTodos() {
        log.debug("Consultando todos los facilitadores de tribu");
        List<TribuFacilResponse> facilitadores = repository.findAll().stream()
                .map(this::toDTO)
                .toList();
        log.debug("Registros tribu-facilitador encontrados: {}", facilitadores.size());
        return facilitadores;
    }

    @Transactional(readOnly = true)
    public TribuFacilResponse obtenerPorId(Long id) {
        log.debug("Consultando registro tribu-facilitador con ID: {}", id);
        return toDTO(buscarEntidad(id));
    }

    @Transactional
    public TribuFacilResponse crear(TribuFacilRequest dto) {
        log.debug("Creando facilitador para la tribu {} con el talento {}",
                dto.id_tribu(), dto.id_estratega());
        TribuFacilitadores tribuFacilitador = new TribuFacilitadores();
        aplicarCampos(tribuFacilitador, dto);

        TribuFacilitadores facilitadorGuardado = repository.save(tribuFacilitador);
        log.info("Facilitador de tribu creado con ID: {}", facilitadorGuardado.getId());
        return toDTO(facilitadorGuardado);
    }

    @Transactional
    public TribuFacilResponse actualizar(Long id, TribuFacilRequest dto) {
        log.debug("Actualizando registro tribu-facilitador con ID: {}", id);
        TribuFacilitadores tribuFacilitador = buscarEntidad(id);
        aplicarCampos(tribuFacilitador, dto);

        TribuFacilitadores facilitadorActualizado = repository.save(tribuFacilitador);
        log.info("Facilitador de tribu actualizado con ID: {}", facilitadorActualizado.getId());
        return toDTO(facilitadorActualizado);
    }

    @Transactional
    public void eliminar(Long id) {
        log.debug("Eliminando registro tribu-facilitador con ID: {}", id);
        if (!repository.existsById(id)) {
            log.warn("No se puede eliminar el registro tribu-facilitador {}: no existe", id);
            throw new RuntimeException("No se puede eliminar. Registro tribu-facilitador no encontrado con ID: " + id);
        }
        repository.deleteById(id);
        log.info("Facilitador de tribu eliminado con ID: {}", id);
    }

    private TribuFacilitadores buscarEntidad(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Registro tribu-facilitador no encontrado con ID: " + id));
    }

    private void aplicarCampos(TribuFacilitadores tribuFacilitador, TribuFacilRequest dto) {
        Tribu tribu = tribuRepository.findById(dto.id_tribu())
                .orElseThrow(() -> new RuntimeException("No se encontró la tribu con ID: " + dto.id_tribu()));
        Talento estratega = talentoRepository.findById(dto.id_estratega())
                .orElseThrow(() -> new RuntimeException("No se encontró el talento estratega con ID: " + dto.id_estratega()));

        validarFacilitadorNoRepetido(tribu, dto.id_estratega(), tribuFacilitador.getId());

        tribuFacilitador.setId_tribu(tribu);
        tribuFacilitador.setId_estratega(estratega);
    }

    private void validarFacilitadorNoRepetido(Tribu tribu, Long idEstratega, Long idActual) {
        boolean repetido = repository.findAll().stream()
                .filter(registro -> idActual == null || !idActual.equals(registro.getId()))
                .filter(registro -> registro.getId_tribu().getId_tribu() == tribu.getId_tribu())
                .anyMatch(registro -> registro.getId_estratega().getId().equals(idEstratega));

        if (repetido) {
            log.warn("No se puede asignar el talento {}: ya es facilitador de la tribu {}",
                    idEstratega, tribu.getId_tribu());
            throw new IllegalArgumentException(
                    "El talento ya está asignado como facilitador a la tribu \"" + tribu.getNombre() + "\".");
        }
    }

    private TribuFacilResponse toDTO(TribuFacilitadores tribuFacilitador) {
        return new TribuFacilResponse(
                tribuFacilitador.getId(),
                tribuFacilitador.getId_tribu().getId_tribu(),
                tribuFacilitador.getId_estratega().getId()
        );
    }
}
