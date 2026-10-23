package com.bcs.management.DTO;


public record TalentoDTO(
        String usuario,
        String nombre,
        String empresa,
        String celular,
        Double ocupacion,
        String cargo
) {}
