package com.bcs.management.Repository;

import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.bcs.management.DTO.Iniciativa.IniciativaFiltro;
import com.bcs.management.DTO.Iniciativa.IniciativaResponse;

public interface IniciativaRepositoryCustom {

    Page<IniciativaResponse> buscarPaginado(IniciativaFiltro filtro,
                                            LocalDate hoy,
                                            Pageable pageable);
}
