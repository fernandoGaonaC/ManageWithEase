package com.bcs.management.DTO.CelulaEstratega;

import com.bcs.management.Entity.Celula;
import com.bcs.management.Entity.CelulaEstrategas;
import com.bcs.management.Entity.Talento;

import jakarta.validation.constraints.NotNull;

public record C_EstrategaRequest(
    @NotNull(message = "Debe existir una célula")
    Long id_celula,

    /* Usuario del talento estratega. */
    @NotNull(message = "El ID del estratega es obligatorio")
    Long id_estratega
) {

    /* Este request solo trae claves foráneas: recibe las entidades ya resueltas. */
    public CelulaEstrategas toEntity(Celula celula, Talento estratega) {
        CelulaEstrategas celulaEstratega = new CelulaEstrategas();
        celulaEstratega.setId_celula(celula);
        celulaEstratega.setId_Estratega(estratega);
        return celulaEstratega;
    }
}
