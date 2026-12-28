package com.bcs.management.Service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.bcs.management.DTO.Iniciativa.IniciativaFiltro;
import com.bcs.management.DTO.Iniciativa.IniciativaResponse;
import com.bcs.management.support.Postgres17TestSupport;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class IniciativaFiltrosTest extends Postgres17TestSupport {

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private IniciativaService iniciativaService;

    @Autowired
    private MockMvc mockMvc;

    private long idTalentoAna;
    private long idTalentoAndres;
    private long idCelulaNorte;
    private long idCelulaSur;
    private long idMigracion;
    private long idReportes;
    private long idFinalizada;
    private long idCompletado;
    private long idAvanceCompleto;

    @BeforeEach
    void sembrar() {
        LocalDate hoy = LocalDate.now();

        idTalentoAna = insertarTalento("amaria", "Ana María");
        idTalentoAndres = insertarTalento("aruiz", "Andrés Ruiz");

        long idTribu = insertarTribu("FIL-01", "Tribu filtros");
        idCelulaNorte = insertarCelula("Célula Norte", idTalentoAna, idTribu);
        idCelulaSur = insertarCelula("Célula Sur", idTalentoAndres, idTribu);

        // Avance 1/3 -> 33.3333 %, mostrado como 33.33 %.
        idMigracion = insertarIniciativa(
                501L, "Migración de plataforma", "En progreso",
                "Modernización de servicios", "Avance según plan",
                hoy.minusDays(1), hoy.plusDays(2), idCelulaNorte, idTalentoAna, true);

        // Avance 2/5 -> 40 %.
        idReportes = insertarIniciativa(
                502L, "Automatización de reportes", "Nueva",
                "Reportes automáticos", null,
                hoy.minusDays(2), hoy.plusDays(3), idCelulaNorte, idTalentoAndres, true);

        // Estado sinónimo de completada sin avance al 100 %.
        idFinalizada = insertarIniciativa(
                503L, "Portal de clientes", "FINALIZADA",
                "Nuevo portal", "Pendiente de cierre",
                hoy.plusDays(1), hoy.plusDays(5), idCelulaSur, idTalentoAndres, true);

        // Estado "Completado" con avance al 100 %.
        idCompletado = insertarIniciativa(
                504L, "Cierre financiero", "Completado",
                "Cierre contable", null,
                hoy.minusDays(10), hoy.minusDays(1), idCelulaSur, idTalentoAna, true);

        // Estado "En progreso" pero con avance al 100 %: se muestra como Completada.
        idAvanceCompleto = insertarIniciativa(
                505L, "Cierre operativo", "En progreso",
                "Cierre de operaciones", null,
                hoy.minusDays(10), hoy.minusDays(1), idCelulaNorte, idTalentoAna, true);

        insertarIniciativa(
                506L, "Iniciativa inactiva", "Nueva",
                "No debe aparecer", null,
                hoy, hoy.plusDays(5), idCelulaNorte, idTalentoAna, false);
    }

    @Test
    void busqueda_contieneSinMayusculasNiTildesEnVariosCampos() {
        assertThat(buscar(new IniciativaFiltro("MIGRACION", null, null, null, null, null)))
                .extracting(IniciativaResponse::id)
                .containsExactly(idMigracion);

        assertThat(buscar(new IniciativaFiltro("modernizacion", null, null, null, null, null)))
                .extracting(IniciativaResponse::id)
                .containsExactly(idMigracion);

        assertThat(buscar(new IniciativaFiltro("segun plan", null, null, null, null, null)))
                .extracting(IniciativaResponse::id)
                .containsExactly(idMigracion);

        assertThat(buscar(new IniciativaFiltro("501", null, null, null, null, null)))
                .extracting(IniciativaResponse::id)
                .containsExactly(idMigracion);

        assertThat(buscar(new IniciativaFiltro("norte", null, null, null, null, null)))
                .extracting(IniciativaResponse::id)
                .containsExactlyInAnyOrder(idMigracion, idReportes, idAvanceCompleto);

        assertThat(buscar(new IniciativaFiltro("ANDRES", null, null, null, null, null)))
                .extracting(IniciativaResponse::id)
                .containsExactlyInAnyOrder(idReportes, idFinalizada);

        assertThat(buscar(new IniciativaFiltro("amaria", null, null, null, null, null)))
                .extracting(IniciativaResponse::id)
                .containsExactlyInAnyOrder(idMigracion, idCompletado, idAvanceCompleto);

        assertThat(buscar(new IniciativaFiltro("no existe", null, null, null, null, null)))
                .isEmpty();

        // Las iniciativas inactivas no aparecen aunque coincidan.
        assertThat(buscar(new IniciativaFiltro("INACTIVA", null, null, null, null, null)))
                .isEmpty();
    }

    @Test
    void filtrosDistintos_seCombinanConAnd() {
        assertThat(buscar(new IniciativaFiltro(
                "reportes", null, idCelulaNorte, idTalentoAndres, null, null)))
                .extracting(IniciativaResponse::id)
                .containsExactly(idReportes);

        assertThat(buscar(new IniciativaFiltro(
                null, null, idCelulaNorte, idTalentoAndres, null, null)))
                .extracting(IniciativaResponse::id)
                .containsExactly(idReportes);

        assertThat(buscar(new IniciativaFiltro(
                "portal", null, idCelulaSur, idTalentoAndres, null, null)))
                .extracting(IniciativaResponse::id)
                .containsExactly(idFinalizada);

        assertThat(buscar(new IniciativaFiltro(
                "portal", null, idCelulaNorte, null, null, null)))
                .isEmpty();

        assertThat(buscar(new IniciativaFiltro(
                null, List.of("Nueva"), idCelulaNorte, null, 35.0, 45.0)))
                .extracting(IniciativaResponse::id)
                .containsExactly(idReportes);

        assertThat(buscar(new IniciativaFiltro(
                null, List.of("Nueva"), idCelulaNorte, null, null, 35.0)))
                .isEmpty();
    }

    @Test
    void estados_multiplesSeCombinanConOrYCompletadaAgrupaSinonimosYAvanceCompleto() {
        assertThat(buscar(new IniciativaFiltro(
                null, List.of("Nueva", "Completada"), null, null, null, null)))
                .extracting(IniciativaResponse::id)
                .containsExactlyInAnyOrder(
                        idReportes, idFinalizada, idCompletado, idAvanceCompleto);

        assertThat(buscar(new IniciativaFiltro(
                null, List.of("Completada"), null, null, null, null)))
                .extracting(IniciativaResponse::id)
                .containsExactlyInAnyOrder(idFinalizada, idCompletado, idAvanceCompleto);

        assertThat(buscar(new IniciativaFiltro(
                null, List.of("nueva"), null, null, null, null)))
                .extracting(IniciativaResponse::id)
                .containsExactly(idReportes);

        // El estado mostrado de una iniciativa con avance al 100 % es Completada,
        // así que no debe aparecer al filtrar por su estado original.
        assertThat(buscar(new IniciativaFiltro(
                null, List.of("En progreso"), null, null, null, null)))
                .extracting(IniciativaResponse::id)
                .containsExactly(idMigracion);

        assertThat(servicioConEstado(idAvanceCompleto)).isEqualTo("Completada");
        assertThat(servicioConEstado(idCompletado)).isEqualTo("Completado");
        assertThat(servicioConEstado(idFinalizada)).isEqualTo("FINALIZADA");
    }

    @Test
    void rangoAvance_esInclusivoYComparaValorRedondeadoADosDecimales() {
        // 501 se muestra como 33.33 %.
        assertThat(buscar(new IniciativaFiltro(null, null, null, null, 33.33, 33.33)))
                .extracting(IniciativaResponse::id)
                .containsExactly(idMigracion);

        assertThat(buscar(new IniciativaFiltro(null, null, null, null, null, 33.33)))
                .extracting(IniciativaResponse::id)
                .containsExactlyInAnyOrder(idFinalizada, idMigracion);

        assertThat(buscar(new IniciativaFiltro(null, null, null, null, 33.34, null)))
                .extracting(IniciativaResponse::id)
                .containsExactlyInAnyOrder(idReportes, idCompletado, idAvanceCompleto);

        assertThat(buscar(new IniciativaFiltro(null, null, null, null, 0.0, 40.0)))
                .extracting(IniciativaResponse::id)
                .containsExactlyInAnyOrder(idMigracion, idReportes, idFinalizada);

        assertThat(buscar(new IniciativaFiltro(null, null, null, null, 100.0, 100.0)))
                .extracting(IniciativaResponse::id)
                .containsExactlyInAnyOrder(idCompletado, idAvanceCompleto);
    }

    @Test
    void paginadoYOrden_incluyenFiltrosYUsanListaBlanca() {
        Page<IniciativaResponse> pagina = iniciativaService.getAllIniciativas(
                PageRequest.of(0, 1, Sort.by(Sort.Direction.DESC, "nombre")),
                new IniciativaFiltro(
                        null, List.of("Nueva", "Completada"), null, null, null, null));

        assertThat(pagina.getTotalElements()).isEqualTo(4);
        assertThat(pagina.getContent()).hasSize(1);
        assertThat(pagina.getContent().get(0).nombre()).isEqualTo("Portal de clientes");

        // Un sort no permitido no debe romper ni inyectar SQL.
        Page<IniciativaResponse> ordenInvalido = iniciativaService.getAllIniciativas(
                PageRequest.of(0, 50, Sort.by("nombre; DROP TABLE iniciativa;--")),
                IniciativaFiltro.vacio());
        assertThat(ordenInvalido.getContent())
                .extracting(IniciativaResponse::id)
                .containsExactly(
                        idMigracion, idReportes, idFinalizada, idCompletado, idAvanceCompleto);

        // El tope de página se aplica también con filtros.
        Page<IniciativaResponse> paginaGrande = iniciativaService.getAllIniciativas(
                PageRequest.of(0, 100), IniciativaFiltro.vacio());
        assertThat(paginaGrande.getSize()).isEqualTo(50);
    }

    @Test
    void validaFiltros() {
        assertThatThrownBy(() -> iniciativaService.getAllIniciativas(
                PageRequest.of(0, 10),
                new IniciativaFiltro(null, null, null, null, 80.0, 20.0)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("mínimo no puede ser mayor");

        assertThatThrownBy(() -> iniciativaService.getAllIniciativas(
                PageRequest.of(0, 10),
                new IniciativaFiltro(null, null, null, null, -1.0, null)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("entre 0 y 100");

        assertThatThrownBy(() -> iniciativaService.getAllIniciativas(
                PageRequest.of(0, 10),
                new IniciativaFiltro(null, null, null, null, null, 100.5)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("entre 0 y 100");

        assertThatThrownBy(() -> iniciativaService.getAllIniciativas(
                PageRequest.of(0, 10),
                new IniciativaFiltro(null, null, 0L, null, null, null)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("célula");

        assertThatThrownBy(() -> iniciativaService.getAllIniciativas(
                PageRequest.of(0, 10),
                new IniciativaFiltro(null, null, null, -2L, null, null)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("líder");
    }

    @Test
    void controlador_aplicaFiltrosYDevuelve400ConParametrosInvalidos() throws Exception {
        mockMvc.perform(get("/api/iniciativa/paginado")
                        .param("q", "MARIA")
                        .param("celula", String.valueOf(idCelulaNorte)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.content[0].nombre").value("Migración de plataforma"));

        mockMvc.perform(get("/api/iniciativa/paginado")
                        .param("estado", "Nueva")
                        .param("estado", "Completada"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(4));

        mockMvc.perform(get("/api/iniciativa/paginado")
                        .param("avanceMin", "33.33")
                        .param("avanceMax", "33.33"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].id_planview").value(501));

        mockMvc.perform(get("/api/iniciativa/paginado")
                        .param("avanceMin", "80")
                        .param("avanceMax", "20"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "El avance mínimo no puede ser mayor que el avance máximo."));

        mockMvc.perform(get("/api/iniciativa/paginado").param("avanceMin", "abc"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/iniciativa/paginado").param("avanceMin", "-1"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/iniciativa/paginado").param("celula", "0"))
                .andExpect(status().isBadRequest());
    }

    private List<IniciativaResponse> buscar(IniciativaFiltro filtro) {
        return iniciativaService.getAllIniciativas(PageRequest.of(0, 50), filtro).getContent();
    }

    private String servicioConEstado(long idIniciativa) {
        return iniciativaService.getAllIniciativas(PageRequest.of(0, 50), IniciativaFiltro.vacio())
                .getContent().stream()
                .filter(iniciativa -> iniciativa.id() == idIniciativa)
                .findFirst()
                .orElseThrow()
                .estado();
    }

    private long insertarTalento(String usuario, String nombre) {
        return jdbc.queryForObject(
                """
                INSERT INTO talentos (usuario, nombre, activo)
                VALUES (?, ?, true)
                RETURNING id
                """,
                Long.class, usuario, nombre);
    }

    private long insertarTribu(String codigo, String nombre) {
        return jdbc.queryForObject(
                """
                INSERT INTO tribu (codigo, nombre, activo)
                VALUES (?, ?, true)
                RETURNING id_tribu
                """,
                Long.class, codigo, nombre);
    }

    private long insertarCelula(String nombre, long idLider, long idTribu) {
        return jdbc.queryForObject(
                """
                INSERT INTO celula (nombre, id_lider, id_tribu, talento_requerido, activo)
                VALUES (?, ?, ?, 5, true)
                RETURNING id_celula
                """,
                Long.class, nombre, idLider, idTribu);
    }

    private long insertarIniciativa(long planview,
                                    String nombre,
                                    String estado,
                                    String descripcion,
                                    String seguimiento,
                                    LocalDate inicio,
                                    LocalDate fin,
                                    long idCelula,
                                    long idTalento,
                                    boolean activo) {
        return jdbc.queryForObject(
                """
                INSERT INTO iniciativa (
                    planview, nombre, estado, personas, capacidad, descripcion,
                    seguimiento, fecha_inicio, fecha_fin, id_celula, id_talento,
                    activo, porcentaje_proyecto
                )
                VALUES (?, ?, ?, 1, 10, ?, ?, CAST(? AS date), CAST(? AS date), ?, ?, ?, 0)
                RETURNING id
                """,
                Long.class,
                planview, nombre, estado, descripcion, seguimiento,
                Date.valueOf(inicio), Date.valueOf(fin), idCelula, idTalento, activo);
    }
}
