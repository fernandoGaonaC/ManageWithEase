package com.bcs.management.Service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bcs.management.DTO.CelulaEstratega.C_EstrategaRequest;
import com.bcs.management.DTO.CelulaEstratega.C_EstrategaResponse;
import com.bcs.management.Entity.Celula;
import com.bcs.management.Entity.CelulaEstrategas;
import com.bcs.management.Entity.Talento;
import com.bcs.management.Repository.CelulaEstrategasRepository;
import com.bcs.management.Repository.CelulaRepository;
import com.bcs.management.Repository.TalentoRepository;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class CelulaEstrategaService {

    private final CelulaEstrategasRepository repository;
    private final CelulaRepository celulaRepository;
    private final TalentoRepository talentoRepository;

    public CelulaEstrategaService(CelulaEstrategasRepository repository,
                                  CelulaRepository celulaRepository,
                                  TalentoRepository talentoRepository) {
        this.repository = repository;
        this.celulaRepository = celulaRepository;
        this.talentoRepository = talentoRepository;
    }

    @Transactional(readOnly = true)
    public List<C_EstrategaResponse> obtenerTodos() {
        log.debug("Consultando todos los estrategas de célula");
        List<C_EstrategaResponse> estrategas = repository.findAll().stream()
                .map(this::toDTO)
                .toList();
        log.debug("Registros célula-estratega encontrados: {}", estrategas.size());
        return estrategas;
    }

    @Transactional(readOnly = true)
    public C_EstrategaResponse obtenerPorId(Long id) {
        log.debug("Consultando registro célula-estratega con ID: {}", id);
        return toDTO(buscarEntidad(id));
    }

    @Transactional
    public C_EstrategaResponse crear(C_EstrategaRequest dto) {
        log.debug("Creando estratega para la célula {} con el talento {}",
                dto.id_celula(), dto.id_estratega());
        CelulaEstrategas celulaEstratega = new CelulaEstrategas();
        aplicarCampos(celulaEstratega, dto);

        CelulaEstrategas estrategaGuardado = repository.save(celulaEstratega);
        log.info("Estratega de célula creado con ID: {}", estrategaGuardado.getId());
        return toDTO(estrategaGuardado);
    }

    @Transactional
    public C_EstrategaResponse actualizar(Long id, C_EstrategaRequest dto) {
        log.debug("Actualizando registro célula-estratega con ID: {}", id);
        CelulaEstrategas celulaEstratega = buscarEntidad(id);
        aplicarCampos(celulaEstratega, dto);

        CelulaEstrategas estrategaActualizado = repository.save(celulaEstratega);
        log.info("Estratega de célula actualizado con ID: {}", estrategaActualizado.getId());
        return toDTO(estrategaActualizado);
    }

    @Transactional
    public void eliminar(Long id) {
        log.debug("Eliminando registro célula-estratega con ID: {}", id);
        if (!repository.existsById(id)) {
            log.warn("No se puede eliminar el registro célula-estratega {}: no existe", id);
            throw new RuntimeException("No se puede eliminar. Registro célula-estratega no encontrado con ID: " + id);
        }
        repository.deleteById(id);
        log.info("Estratega de célula eliminado con ID: {}", id);
    }

    private CelulaEstrategas buscarEntidad(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Registro célula-estratega no encontrado con ID: " + id));
    }

    private void aplicarCampos(CelulaEstrategas celulaEstratega, C_EstrategaRequest dto) {
        Celula celula = celulaRepository.findById(dto.id_celula())
                .orElseThrow(() -> new RuntimeException("No se encontró la célula con ID: " + dto.id_celula()));
        Talento estratega = talentoRepository.findById(dto.id_estratega())
                .orElseThrow(() -> new RuntimeException("No se encontró el talento estratega con ID: " + dto.id_estratega()));

        validarEstrategaNoRepetido(celula, dto.id_estratega(), celulaEstratega.getId());

        celulaEstratega.setId_celula(celula);
        celulaEstratega.setId_Estratega(estratega);
    }

    private void validarEstrategaNoRepetido(Celula celula, Long idEstratega, Long idActual) {
        boolean repetido = repository.findAll().stream()
                .filter(registro -> idActual == null || !idActual.equals(registro.getId()))
                .filter(registro -> registro.getId_celula().getId_celula() == celula.getId_celula())
                .anyMatch(registro -> registro.getId_Estratega().getId().equals(idEstratega));

        if (repetido) {
            log.warn("No se puede asignar el estratega {}: ya está en la célula {}",
                    idEstratega, celula.getId_celula());
            throw new IllegalArgumentException(
                    "El estratega ya está asignado a la célula \"" + celula.getNombre() + "\".");
        }
    }

    private C_EstrategaResponse toDTO(CelulaEstrategas celulaEstratega) {
        return new C_EstrategaResponse(
                celulaEstratega.getId(),
                celulaEstratega.getId_celula().getId_celula(),
                celulaEstratega.getId_Estratega().getId()
        );
    }
}
