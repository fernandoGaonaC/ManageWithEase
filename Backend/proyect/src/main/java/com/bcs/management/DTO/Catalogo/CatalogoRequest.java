package com.bcs.management.DTO.Catalogo;

import com.bcs.management.Entity.TipoCatalogo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CatalogoRequest(
    @NotNull(message = "El tipo de catálogo es obligatorio")
    TipoCatalogo tipo,
    @NotBlank(message = "El valor de la opción es obligatorio")
    @Size(max = 100, message = "El valor no puede superar los 100 caracteres")
    String valor
) {
}
