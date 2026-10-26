package com.bcs.management.Service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bcs.management.DTO.Celula.*;
import com.bcs.management.Entity.Celula;
import com.bcs.management.Entity.Talento;
import com.bcs.management.Entity.Tribu;
import com.bcs.management.Repository.CelulaRepository;
import com.bcs.management.Repository.TalentoRepository;
import com.bcs.management.Repository.TribuRepository;

@Service
public class CelulaService {

    private final CelulaRepository repository;
    private final TribuRepository tribuRepository;
    private final TalentoRepository talentoRepository;

    public CelulaService(CelulaRepository repository,
                         TribuRepository tribuRepository,
                         TalentoRepository talentoRepository) {
        this.repository = repository;
        this.tribuRepository = tribuRepository;
        this.talentoRepository = talentoRepository;
    }

    @Transactional(readOnly = true)
    public List<CelulaResponse> getAllCelulas() {
        return repository.findAll().stream()
                .map(this::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public CelulaResponse getCelulaById(Long id) {
        return toDTO(buscarEntidad(id));
    }

    @Transactional
    public CelulaRequest guardar(CelulaRequest dto) {
        Celula celula = new Celula();
        celula.setNombre(dto.nombre());
        celula.setTribu(resolverTribu(dto.id_tribu()));
        celula.setId_Lider(resolverLider(dto.id_lider()));
        celula.setTalentoRequerido(dto.talentoRequerido());

        return toDTO(repository.save(celula));
    }

    @Transactional
    public CelulaResponse actualizar(Long id, CelulaResponse dto) {
        Celula celula = buscarEntidad(id);
        celula.setNombre(dto.nombre());
        celula.setTribu(resolverTribu(dto.id_tribu()));
        celula.setId_Lider(resolverLider(dto.id_lider()));
        celula.setTalentoRequerido(dto.talentoRequerido());

        return toDTO(repository.save(celula));
    }

    @Transactional
    public void eliminarCelula(long id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("No se puede eliminar. Célula no encontrada con ID: " + id);
        }
        repository.deleteById(id);
    }

    private Celula buscarEntidad(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Célula no encontrada con ID: " + id));
    }

    private Tribu resolverTribu(long idTribu) {
        return tribuRepository.findById(idTribu)
                .orElseThrow(() -> new RuntimeException("No se encontró la Tribu con ID: " + idTribu));
    }

    private Talento resolverLider(String usuario) {
        if (usuario == null || usuario.isBlank()) {
            return null;
        }
        return talentoRepository.findByUsuario(usuario)
                .orElseThrow(() -> new RuntimeException("No se encontró el talento líder con usuario: " + usuario));
    }

    private CelulaResponse toDTO(Celula celula) {
        String idLider = celula.getId_Lider() != null ? celula.getId_Lider().getUsuario() : null;
        return new CelulaResponseDTO(
                celula.getId_celula(),
                celula.getNombre(),
                idLider,
                celula.getTribu().getId_tribu(),
                celula.getTalentoRequerido()
        );
    }
}
