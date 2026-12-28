package com.bcs.management.Repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.bcs.management.DTO.Talento.TalentoFiltro;
import com.bcs.management.DTO.Talento.TalentoResponse;

public interface TalentoRepositoryCustom {

    Page<TalentoResponse> buscarPaginado(TalentoFiltro filtro, LocalDate hoy, Pageable pageable);

    List<String> listarEmpresas();
}
