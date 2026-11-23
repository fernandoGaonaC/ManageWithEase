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
        return repository.findAll().stream()
                .map(this::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public C_EstrategaResponse obtenerPorId(Long id) {
        return toDTO(buscarEntidad(id));
    }

    @Transactional
    public C_EstrategaResponse crear(C_EstrategaRequest dto) {
        CelulaEstrategas celulaEstratega = new CelulaEstrategas();
        aplicarCampos(celulaEstratega, dto);

        return toDTO(repository.save(celulaEstratega));
    }

    @Transactional
    public C_EstrategaResponse actualizar(Long id, C_EstrategaRequest dto) {
        CelulaEstrategas celulaEstratega = buscarEntidad(id);
        aplicarCampos(celulaEstratega, dto);

        return toDTO(repository.save(celulaEstratega));
    }

    @Transactional
    public void eliminar(Long id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("No se puede eliminar. Registro célula-estratega no encontrado con ID: " + id);
        }
        repository.deleteById(id);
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
