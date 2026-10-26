package com.bcs.management.DTO.Celula;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CelulaRequest(
   @NotBlank(message = "El nombre de la célula es obligatorio")
    @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
    String nombre,

    @NotNull (message = "El ID del líder es obligatorio")
    Long idLider,

    @NotNull(message = "El ID de la tribu es obligatoria")
    Long idTribu,

    @NotNull ( message = "El ID del lider  es obligatorio")
    Long talentoRequerido

) {

}
