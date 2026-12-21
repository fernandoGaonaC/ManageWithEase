package com.bcs.management.DTO.Catalogo;

import com.bcs.management.Entity.CatalogoOpcion;
import com.bcs.management.Entity.TipoCatalogo;

public record CatalogoResponse(
    Long id,
    TipoCatalogo tipo,
    String valor,
    Integer orden,
    Boolean activo
) {

    public static CatalogoResponse fromEntity(CatalogoOpcion opcion) {
        return new CatalogoResponse(
                opcion.getId(),
                opcion.getTipo(),
                opcion.getValor(),
                opcion.getOrden(),
                opcion.getActivo()
        );
    }
}
