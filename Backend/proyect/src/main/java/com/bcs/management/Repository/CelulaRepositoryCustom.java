package com.bcs.management.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.bcs.management.DTO.Celula.CelulaFiltro;
import com.bcs.management.DTO.Celula.CelulaResponse;

public interface CelulaRepositoryCustom {

    Page<CelulaResponse> findAllPaginado(Pageable pageable, CelulaFiltro filtro);
}
