package com.bcs.management.DTO.Celula;

public record CelulaResponse(
    Long id_celula,
    String nombre,
    Long id_lider,
    Long id_tribu,
    int talento_requerido
) {

}
