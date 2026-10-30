package com.bcs.management.DTO.Especialidad;

import com.bcs.management.Entity.Especialidad;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
public record EspecialidadRequest(
    @NotBlank(message = "El nombre de la especialidad es obligatorio")
    @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
    String nombre,

    @NotBlank(message = "El área de la especialidad es obligatoria")
    @Size(max = 100, message = "El área no puede superar los 100 caracteres")
    String area
) {
public Especialidad toEntity(){
    Especialidad entidad= new Especialidad();
    entidad.setNombre(nombre);
    entidad.setArea(area);
    return entidad;
}
}
