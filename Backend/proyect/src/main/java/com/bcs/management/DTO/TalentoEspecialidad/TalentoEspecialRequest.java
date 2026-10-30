package com.bcs.management.DTO.TalentoEspecialidad;

import com.bcs.management.Entity.Especialidad;
import com.bcs.management.Entity.Talento;
import com.bcs.management.Entity.TalentoEspecialidad;

import jakarta.validation.constraints.NotNull;

public record TalentoEspecialRequest(
    /* ID del talento. */
    @NotNull(message = "El ID del talento es obligatorio")
    Long id_talento,

    @NotNull(message = "El ID de la especialidad es obligatorio")
    Long id_especialidad
) {

    /* Este request solo trae claves foráneas: recibe las entidades ya resueltas. */
    public TalentoEspecialidad toEntity(Talento talento, Especialidad especialidad) {
        TalentoEspecialidad talentoEspecialidad = new TalentoEspecialidad();
        talentoEspecialidad.setTalento(talento);
        talentoEspecialidad.setEspecialidad(especialidad);
        return talentoEspecialidad;
    }
}
