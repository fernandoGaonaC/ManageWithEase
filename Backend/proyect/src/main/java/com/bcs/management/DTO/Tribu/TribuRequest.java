package com.bcs.management.DTO.Tribu;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record TribuRequest(
    @NotBlank(message = "debe tener un nombre valido") 
    String nombre,
    @NotNull(message = "debe de estar asociado a un lider")
    @Positive(message = "El ID del líder debe ser un número positivo") 
    Long Lider
) {

}
