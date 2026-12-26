package com.bcs.management.Service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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

import com.bcs.management.DTO.Celula.CelulaFiltro;
import com.bcs.management.DTO.Celula.CelulaResponse;
import com.bcs.management.support.Postgres17TestSupport;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class CelulaFiltrosTest extends Postgres17TestSupport {

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private CelulaService celulaService;

    @Autowired
    private MockMvc mockMvc;

    private long idTribuGestion;
    private long idTribuTecnologia;
    private long idLiderAna;
    private long idLiderAndres;
    private long idCelulaDiseno;
    private long idCelulaBackend;
    private long idCelulaDatos;

    @BeforeEach
    void sembrar() {
        idLiderAna = insertarTalento("amaria", "Ana María");
        idLiderAndres = insertarTalento("aruiz", "Andrés Ruiz");
        long idLiderBeatriz = insertarTalento("bperez", "Beatriz Pérez");

        idTribuGestion = insertarTribu("GES-01", "Gestión Humana");
        idTribuTecnologia = insertarTribu("TEC-02", "Tecnología");

        idCelulaDiseno = insertarCelula("Célula Diseño", idLiderAna, idTribuGestion, 5, true);
        idCelulaBackend = insertarCelula("Célula Backend", idLiderAndres, idTribuGestion, 10, true);
        idCelulaDatos = insertarCelula("Célula Datos", idLiderBeatriz, idTribuTecnologia, 0, true);
        insertarCelula("Célula Inactiva", idLiderAna, idTribuGestion, 5, false);
    }

    @Test
    void busqueda_contieneSinMayusculasNiTildesEnCelulaTribuYCodigo() {
        assertThat(buscar(new CelulaFiltro("DISENO", null, null, null, null)))
                .extracting(CelulaResponse::id_celula)
                .containsExactly(idCelulaDiseno);

        assertThat(buscar(new CelulaFiltro("gestion", null, null, null, null)))
                .extracting(CelulaResponse::id_celula)
                .containsExactlyInAnyOrder(idCelulaDiseno, idCelulaBackend);

        assertThat(buscar(new CelulaFiltro("tec-02", null, null, null, null)))
                .extracting(CelulaResponse::id_celula)
                .containsExactly(idCelulaDatos);

        assertThat(buscar(new CelulaFiltro("no existe", null, null, null, null)))
                .isEmpty();

        // Las células inactivas no aparecen aunque coincidan.
        assertThat(buscar(new CelulaFiltro("INACTIVA", null, null, null, null)))
                .isEmpty();
    }

    @Test
    void busqueda_encuentraPorNombreYUsuarioDelLider() {
        assertThat(buscar(new CelulaFiltro("ANDRES", null, null, null, null)))
                .extracting(CelulaResponse::id_celula)
                .containsExactly(idCelulaBackend);

        assertThat(buscar(new CelulaFiltro("amaria", null, null, null, null)))
                .extracting(CelulaResponse::id_celula)
                .containsExactly(idCelulaDiseno);
    }

    @Test
    void filtrosDistintos_seCombinanConAnd() {
        assertThat(buscar(new CelulaFiltro(null, idTribuGestion, idLiderAndres, null, null)))
                .extracting(CelulaResponse::id_celula)
                .containsExactly(idCelulaBackend);

        assertThat(buscar(new CelulaFiltro(null, idTribuGestion, null, 6, null)))
                .extracting(CelulaResponse::id_celula)
                .containsExactly(idCelulaBackend);

        assertThat(buscar(new CelulaFiltro("celula", idTribuTecnologia, null, null, null)))
                .extracting(CelulaResponse::id_celula)
                .containsExactly(idCelulaDatos);

        assertThat(buscar(new CelulaFiltro("backend", idTribuTecnologia, null, null, null)))
                .isEmpty();
    }

    @Test
    void rangoTalentoRequerido_esInclusivo() {
        assertThat(buscar(new CelulaFiltro(null, null, null, 5, 5)))
                .extracting(CelulaResponse::id_celula)
                .containsExactly(idCelulaDiseno);

        assertThat(buscar(new CelulaFiltro(null, null, null, 0, 0)))
                .extracting(CelulaResponse::id_celula)
                .containsExactly(idCelulaDatos);

        assertThat(buscar(new CelulaFiltro(null, null, null, 6, 9)))
                .isEmpty();

        assertThat(buscar(new CelulaFiltro(null, null, null, 0, 10)))
                .extracting(CelulaResponse::id_celula)
                .containsExactlyInAnyOrder(idCelulaDiseno, idCelulaBackend, idCelulaDatos);
    }

    @Test
    void paginadoYOrden_incluyenFiltrosYUsanListaBlanca() {
        Page<CelulaResponse> pagina = celulaService.getAllCelulas(
                PageRequest.of(0, 1, Sort.by(Sort.Direction.DESC, "nombre")),
                new CelulaFiltro("celula", null, null, null, null));

        assertThat(pagina.getTotalElements()).isEqualTo(3);
        assertThat(pagina.getContent()).hasSize(1);
        assertThat(pagina.getContent().get(0).nombre()).isEqualTo("Célula Diseño");

        // Un sort no permitido no debe romper ni inyectar SQL.
        Page<CelulaResponse> ordenInvalido = celulaService.getAllCelulas(
                PageRequest.of(0, 10, Sort.by("nombre; DROP TABLE celula;--")),
                CelulaFiltro.vacio());
        assertThat(ordenInvalido.getContent())
                .extracting(CelulaResponse::id_celula)
                .containsExactly(idCelulaDiseno, idCelulaBackend, idCelulaDatos);

        // El tope de página se aplica también con filtros.
        Page<CelulaResponse> paginaGrande = celulaService.getAllCelulas(
                PageRequest.of(0, 100), CelulaFiltro.vacio());
        assertThat(paginaGrande.getSize()).isEqualTo(50);
    }

    @Test
    void validaFiltros() {
        assertThatThrownBy(() -> celulaService.getAllCelulas(
                PageRequest.of(0, 10),
                new CelulaFiltro(null, null, null, 10, 5)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("mínimos no pueden ser mayores");

        assertThatThrownBy(() -> celulaService.getAllCelulas(
                PageRequest.of(0, 10),
                new CelulaFiltro(null, null, null, -1, null)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("mayores o iguales a 0");

        assertThatThrownBy(() -> celulaService.getAllCelulas(
                PageRequest.of(0, 10),
                new CelulaFiltro(null, 0L, null, null, null)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("tribu");

        assertThatThrownBy(() -> celulaService.getAllCelulas(
                PageRequest.of(0, 10),
                new CelulaFiltro(null, null, -2L, null, null)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("líder");
    }

    @Test
    void controlador_aplicaFiltrosYDevuelve400ConParametrosInvalidos() throws Exception {
        mockMvc.perform(get("/api/celula/paginado")
                        .param("q", "gestion")
                        .param("talentoRequeridoMin", "5")
                        .param("talentoRequeridoMax", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.content[0].nombre").value("Célula Diseño"));

        mockMvc.perform(get("/api/celula/paginado")
                        .param("tribu", String.valueOf(idTribuTecnologia)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].id_celula").value(idCelulaDatos));

        mockMvc.perform(get("/api/celula/paginado")
                        .param("talentoRequeridoMin", "10")
                        .param("talentoRequeridoMax", "5"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "Los talentos requeridos mínimos no pueden ser mayores que los máximos."));

        mockMvc.perform(get("/api/celula/paginado").param("talentoRequeridoMin", "abc"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/celula/paginado").param("tribu", "xyz"))
                .andExpect(status().isBadRequest());
    }

    private List<CelulaResponse> buscar(CelulaFiltro filtro) {
        return celulaService.getAllCelulas(PageRequest.of(0, 50), filtro).getContent();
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

    private long insertarCelula(String nombre,
                                long idLider,
                                long idTribu,
                                int talentoRequerido,
                                boolean activo) {
        return jdbc.queryForObject(
                """
                INSERT INTO celula (nombre, id_lider, id_tribu, talento_requerido, activo)
                VALUES (?, ?, ?, ?, ?)
                RETURNING id_celula
                """,
                Long.class, nombre, idLider, idTribu, talentoRequerido, activo);
    }
}
