package com.bcs.management.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.bcs.management.Entity.Celula;

public interface CelulaRepositoryCustom {

    Page<Celula> findAllPaginado(Pageable pageable);
}
