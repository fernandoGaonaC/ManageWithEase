package com.bcs.management.DTO.TalentoCelula;

import com.bcs.management.Entity.TalentoCelula;

import jakarta.validation.constraints.NotNull;

public record TalentoCelulaRequest(
    @NotNull(message = "El ID de la célula es obligatorio")
    Long id_celula,

    /* Usuario del talento asignado a la célula. */
    @NotNull(message = "El ID del talento es obligatorio")
    Long id_talento,

    String rol_celula
) {

    /* Mapea los campos simples. La célula y el talento los resuelve el servicio. */
    public TalentoCelula toEntity() {
        TalentoCelula talentoCelula = new TalentoCelula();
        talentoCelula.setRolCelula(rol_celula);
        return talentoCelula;
    }
}
