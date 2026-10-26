package com.bcs.management.DTO.Celula;


public record CelulaResponse(
    Long idCelula,
    String nombre,
    Long idLider,
    Long idTribu,
    int talentoRequerido
) {}
