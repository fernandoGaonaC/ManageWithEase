package com.bcs.management.Service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bcs.management.DTO.Talento.TalentoRequest;
import com.bcs.management.DTO.Talento.TalentoResponse;
import com.bcs.management.Entity.Talento;
import com.bcs.management.Repository.TalentoRepository;

@Service
public class TalentoService {

    private final TalentoRepository talentoRepository;
    private final DetalleService detalleService;

    public TalentoService(TalentoRepository talentoRepository, DetalleService detalleService) {
        this.talentoRepository = talentoRepository;
        this.detalleService = detalleService;
    }

    @Transactional(readOnly = true)
    public List<TalentoResponse> getAllTalentos() {
        return talentoRepository.findAll().stream()
                .map(this::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public TalentoResponse getTalentoById(Long id) {
        return toDTO(buscarEntidad(id));
    }

    @Transactional
    public TalentoResponse saveTalento(TalentoRequest dto) {
        if (dto.usuario() == null || dto.usuario().isBlank()) {
            throw new RuntimeException("El usuario del talento es obligatorio.");
        }
        if (talentoRepository.existsByUsuario(dto.usuario())) {
            throw new RuntimeException("Ya existe un talento con el usuario: " + dto.usuario());
        }

        Talento talento = new Talento();
        talento.setUsuario(dto.usuario());
        aplicarCampos(talento, dto);
        talento.setOcupacion(0.0);

        return toDTO(talentoRepository.save(talento));
    }

    @Transactional
    public TalentoResponse updateTalento(Long id, TalentoRequest dto) {
        Talento talento = buscarEntidad(id);
        aplicarCampos(talento, dto);

        return toDTO(talentoRepository.save(talento));
    }

    @Transactional
    public void deleteTalento(Long id) {
        Talento talento = buscarEntidad(id);
        talentoRepository.delete(talento);
    }

    private Talento buscarEntidad(Long id) {
        return talentoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Talento no encontrado con el ID: " + id));
    }

    private void aplicarCampos(Talento talento, TalentoRequest dto) {
        talento.setNombre(dto.nombre());
        talento.setEmpresa(dto.empresa());
        talento.setCelular(dto.celular());
        talento.setCargo(dto.cargo());
        talento.setRol(dto.rol());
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
