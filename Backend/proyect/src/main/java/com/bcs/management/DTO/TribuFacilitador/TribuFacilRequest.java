package com.bcs.management.DTO.TribuFacilitador;

import com.bcs.management.Entity.Talento;
import com.bcs.management.Entity.Tribu;
import com.bcs.management.Entity.TribuFacilitadores;

import jakarta.validation.constraints.NotNull;

public record TribuFacilRequest(
    @NotNull(message = "El ID de la tribu es obligatorio")
    Long id_tribu,

    /* ID del talento facilitador. */
    @NotNull(message = "El ID del estratega es obligatorio")
    Long id_estratega
) {

    /* Este request solo trae claves foráneas: recibe las entidades ya resueltas. */
    public TribuFacilitadores toEntity(Tribu tribu, Talento estratega) {
        TribuFacilitadores tribuFacilitador = new TribuFacilitadores();
        tribuFacilitador.setId_tribu(tribu);
        tribuFacilitador.setId_estratega(estratega);
        return tribuFacilitador;
    }
}
