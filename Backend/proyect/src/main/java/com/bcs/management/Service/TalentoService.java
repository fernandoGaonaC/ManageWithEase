package com.bcs.management.Service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

import com.bcs.management.DTO.TalentoDTO;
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

    public List<Talento> getAllTalentos() {
        List<Talento> talentos = talentoRepository.findAll();
        talentos.forEach(this::recalcularOcupacion);
        return talentos;
    }

    public Talento getTalentoById(String id) {
        Talento talento = talentoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Talento no encontrado con el ID: " + id));
        recalcularOcupacion(talento);
        return talento;
    }

    /** La ocupación es autocalculada: suma de la carga real del talento en sus iniciativas. */
    private void recalcularOcupacion(Talento talento) {
        talento.setOcupacion(detalleService.calcularOcupacion(talento.getUsuario()));
    }

    @Transactional
    public Talento saveTalento(TalentoDTO dto) {
        Talento tal = new Talento();
        tal.setUsuario(dto.getUsuario());
        tal.setNombre(dto.getNombre());
        tal.setEmpresa(dto.getEmpresa());
        tal.setCelular(dto.getCelular());
        tal.setCanal(dto.getCanal());
        tal.setOcupacion(detalleService.calcularOcupacion(dto.getUsuario()));
        return talentoRepository.save(tal);
    }

    // 1. CORREGIDO: Ahora recibe TalentoDTO y actualiza todos tus campos de negocio reales
    @Transactional
    public Talento updateTalento(String id, TalentoDTO dto) {
        // Buscamos el talento en la base de datos usando el String ID (usuario)
        Talento talentoExistente = talentoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("No se puede actualizar. Talento no encontrado con ID: " + id));
        
        // Mapeamos los campos reales confirmados de tu DTO
        talentoExistente.setNombre(dto.getNombre());
        talentoExistente.setEmpresa(dto.getEmpresa());
        talentoExistente.setCelular(dto.getCelular());
        talentoExistente.setCanal(dto.getCanal());
        talentoExistente.setOcupacion(detalleService.calcularOcupacion(id));
        // Nota: Normalmente el 'usuario' (ID) no se modifica en un PUT porque es la llave primaria.
        
        return talentoRepository.save(talentoExistente);
    }

    @Transactional 
    public void deleteTalentoById(String id) {
        if (!talentoRepository.existsById(id)) {
            throw new RuntimeException("No se puede eliminar. Talento no encontrado con ID: " + id);
        }
        talentoRepository.deleteById(id);
    }
}
