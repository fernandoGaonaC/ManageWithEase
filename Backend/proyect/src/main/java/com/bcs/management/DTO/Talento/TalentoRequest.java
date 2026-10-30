package com.bcs.management.DTO.Talento;

import com.bcs.management.Entity.Talento;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TalentoRequest(
    @NotBlank(message = "El usuario del talento es obligatorio")
    @Size(max = 40, message = "El usuario no puede superar los 40 caracteres")
    String usuario,

    @NotBlank(message = "El nombre del talento es obligatorio")
    @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
    String nombre,

    String empresa,

    String celular,

    String cargo,

    String rol
) {

    /* Todos los campos del request son simples: se mapean directamente. */
    public Talento toEntity() {
        Talento talento = new Talento();
        talento.setUsuario(usuario);
        talento.setNombre(nombre);
        talento.setEmpresa(empresa);
        talento.setCelular(celular);
        talento.setCargo(cargo);
        talento.setRol(rol);
        return talento;
    }
}
