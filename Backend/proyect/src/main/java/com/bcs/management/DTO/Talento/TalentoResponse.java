package com.bcs.management.DTO.Talento;

public record TalentoResponse(
    Long id,
    String usuario,
    String nombre,
    String empresa,
    String celular,
    Double ocupacion,
    String cargo,
    String rol
) {

}
