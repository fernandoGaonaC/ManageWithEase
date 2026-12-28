package com.bcs.management.Service;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

class PaginacionSeguraTest {

    @Test
    void limitar_reduceElTamanoMaximoA50YConservaPaginaYOrden() {
        Pageable original = PageRequest.of(2, 100, Sort.by(Sort.Direction.DESC, "nombre"));

        Pageable limitado = PaginacionSegura.limitar(original);

        assertThat(limitado.getPageNumber()).isEqualTo(2);
        assertThat(limitado.getPageSize()).isEqualTo(50);
        assertThat(limitado.getSort()).isEqualTo(original.getSort());
    }

    @Test
    void limitar_noModificaPaginasDentroDelLimite() {
        Pageable original = PageRequest.of(1, 20);

        assertThat(PaginacionSegura.limitar(original)).isSameAs(original);
    }

    @Test
    void sanitizarOrden_ignoraPropiedadesNoPermitidasYUsaDefectoSiNoQuedaNinguna() {
        Map<String, String> permitidas = Map.of("nombre", "nombre", "id_celula", "id_celula");
        Sort defecto = Sort.by(Sort.Direction.ASC, "id_celula");

        Sort valido = PaginacionSegura.sanitizarOrden(
                Sort.by(Sort.Direction.DESC, "nombre").and(Sort.by("desconocida")),
                permitidas,
                defecto);

        assertThat(valido).containsExactly(new Sort.Order(Sort.Direction.DESC, "nombre"));

        Sort invalido = PaginacionSegura.sanitizarOrden(
                Sort.by("desconocida"), permitidas, defecto);
        assertThat(invalido).isEqualTo(defecto);
    }

    @Test
    void limitarYOrdenar_aplicaAmbasReglas() {
        Pageable original = PageRequest.of(0, 80, Sort.by(Sort.Direction.ASC, "id"));

        Pageable resultado = PaginacionSegura.limitarYOrdenar(
                original,
                Map.of("id", "id"),
                Sort.by(Sort.Direction.ASC, "id"));

        assertThat(resultado.getPageSize()).isEqualTo(50);
        assertThat(resultado.getSort()).containsExactly(new Sort.Order(Sort.Direction.ASC, "id"));
    }
}
