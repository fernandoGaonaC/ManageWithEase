package com.bcs.management.Service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bcs.management.DTO.CelulaEstrategaDTO;
import com.bcs.management.DTO.CelulaEstrategaResponseDTO;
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
    public List<CelulaEstrategaResponseDTO> obtenerTodos() {
        return repository.findAll().stream()
                .map(this::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public CelulaEstrategaResponseDTO obtenerPorId(Long id) {
        return toDTO(buscarEntidad(id));
    }

    @Transactional
    public CelulaEstrategaResponseDTO crear(CelulaEstrategaDTO dto) {
        CelulaEstrategas celulaEstratega = new CelulaEstrategas();
        aplicarCampos(celulaEstratega, dto);

        return toDTO(repository.save(celulaEstratega));
    }

    @Transactional
    public CelulaEstrategaResponseDTO actualizar(Long id, CelulaEstrategaDTO dto) {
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

    private void aplicarCampos(CelulaEstrategas celulaEstratega, CelulaEstrategaDTO dto) {
        Celula celula = celulaRepository.findById(dto.id_celula())
                .orElseThrow(() -> new RuntimeException("No se encontró la célula con ID: " + dto.id_celula()));
        Talento estratega = talentoRepository.findByUsuario(dto.id_estratega())
                .orElseThrow(() -> new RuntimeException("No se encontró el talento estratega con usuario: " + dto.id_estratega()));

        celulaEstratega.setId_celula(celula);
        celulaEstratega.setId_Estratega(estratega);
    }

    private CelulaEstrategaResponseDTO toDTO(CelulaEstrategas celulaEstratega) {
        return new CelulaEstrategaResponseDTO(
                celulaEstratega.getId(),
                celulaEstratega.getId_celula().getId_celula(),
                celulaEstratega.getId_Estratega().getUsuario()
        );
    }
}
