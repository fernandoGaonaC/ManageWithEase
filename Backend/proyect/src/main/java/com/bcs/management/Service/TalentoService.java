package com.bcs.management.Service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bcs.management.DTO.TalentoDTO;
import com.bcs.management.DTO.TalentoResponseDTO;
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
    public List<TalentoResponseDTO> getAllTalentos() {
        return talentoRepository.findAll().stream()
                .map(this::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public TalentoResponseDTO getTalentoByUsuario(String usuario) {
        return toDTO(buscarEntidad(usuario));
    }

    @Transactional
    public TalentoResponseDTO saveTalento(TalentoDTO dto) {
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
    public TalentoResponseDTO updateTalento(String usuario, TalentoDTO dto) {
        Talento talento = buscarEntidad(usuario);
        aplicarCampos(talento, dto);

        return toDTO(talentoRepository.save(talento));
    }

    @Transactional
    public void deleteTalentoByUsuario(String usuario) {
        Talento talento = buscarEntidad(usuario);
        talentoRepository.delete(talento);
    }

    private Talento buscarEntidad(String usuario) {
        return talentoRepository.findByUsuario(usuario)
                .orElseThrow(() -> new RuntimeException("Talento no encontrado con el usuario: " + usuario));
    }

    private void aplicarCampos(Talento talento, TalentoDTO dto) {
        talento.setNombre(dto.nombre());
        talento.setEmpresa(dto.empresa());
        talento.setCelular(dto.celular());
        talento.setCargo(dto.cargo());
        talento.setRol(dto.rol());
    }

    private TalentoResponseDTO toDTO(Talento talento) {
        double ocupacion = detalleService.calcularOcupacion(talento.getUsuario());
        return new TalentoResponseDTO(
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
