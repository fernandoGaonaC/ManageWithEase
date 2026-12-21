package com.bcs.management.Service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bcs.management.DTO.Catalogo.CatalogoRequest;
import com.bcs.management.DTO.Catalogo.CatalogoResponse;
import com.bcs.management.Entity.CatalogoOpcion;
import com.bcs.management.Entity.TipoCatalogo;
import com.bcs.management.Exceptions.ReglaNegocioException;
import com.bcs.management.Repository.CatalogoOpcionRepository;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class CatalogoService {

    private final CatalogoOpcionRepository repository;

    public CatalogoService(CatalogoOpcionRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<CatalogoResponse> listar(TipoCatalogo tipo) {
        return repository.findByTipoOrderByOrdenAscValorAsc(tipo).stream()
                .map(CatalogoResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<String> listarValores(TipoCatalogo tipo) {
        return repository.findByTipoOrderByOrdenAscValorAsc(tipo).stream()
                .map(CatalogoOpcion::getValor)
                .toList();
    }

    @Transactional
    public CatalogoResponse crear(CatalogoRequest dto) {
        String valor = normalizar(dto.valor());
        validarDuplicado(dto.tipo(), valor, null);

        CatalogoOpcion opcion = new CatalogoOpcion();
        opcion.setTipo(dto.tipo());
        opcion.setValor(valor);
        opcion.setOrden(repository.maxOrden(dto.tipo()) + 1);
        opcion.setActivo(true);

        CatalogoOpcion guardada = repository.save(opcion);
        log.info("Opción de catálogo creada: {} - {}", guardada.getTipo(), guardada.getValor());
        return CatalogoResponse.fromEntity(guardada);
    }

    @Transactional
    public CatalogoResponse actualizar(Long id, CatalogoRequest dto) {
        CatalogoOpcion opcion = buscarEntidad(id);
        String valor = normalizar(dto.valor());
        validarDuplicado(dto.tipo(), valor, id);

        opcion.setTipo(dto.tipo());
        opcion.setValor(valor);

        CatalogoOpcion actualizada = repository.save(opcion);
        log.info("Opción de catálogo actualizada con ID: {}", id);
        return CatalogoResponse.fromEntity(actualizada);
    }

    @Transactional
    public void eliminar(Long id) {
        CatalogoOpcion opcion = buscarEntidad(id);
        opcion.setActivo(false);
        repository.save(opcion);
        log.info("Opción de catálogo desactivada con ID: {}", id);
    }

    private CatalogoOpcion buscarEntidad(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ReglaNegocioException(
                        "No existe la opción de catálogo con ID: " + id));
    }

    private void validarDuplicado(TipoCatalogo tipo, String valor, Long id) {
        boolean existe = id == null
                ? repository.existsByTipoAndValorIgnoreCase(tipo, valor)
                : repository.existsByTipoAndValorIgnoreCaseAndIdNot(tipo, valor, id);
        if (existe) {
            throw new ReglaNegocioException(
                    "Ya existe la opción \"" + valor + "\" en este catálogo.");
        }
    }

    private String normalizar(String valor) {
        return valor == null ? "" : valor.trim();
    }
}
