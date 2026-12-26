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

import com.bcs.management.DTO.Talento.TalentoFiltro;
import com.bcs.management.DTO.Talento.TalentoResponse;
import com.bcs.management.support.Postgres17TestSupport;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class TalentoFiltrosTest extends Postgres17TestSupport {

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private TalentoService talentoService;

    @Autowired
    private MockMvc mockMvc;

    private long idAna;
    private long idAndres;
    private long idBeatriz;

    @BeforeEach
    void sembrar() {
        long idLider = insertarTalento("amaria", "Ana María", "Acme", "Desarrolladora",
                "Backend", "3001112233", true);
        idAna = idLider;
        idAndres = insertarTalento("aruiz", "Andrés Ruiz", "Acme", "Analista",
                "Frontend", "3009998877", true);
        idBeatriz = insertarTalento("bperez", "Beatriz Pérez", "Globant", "Analista",
                "Backend", "3105550000", true);
        insertarTalento("inactivo", "Talento Inactivo", "Acme", "Analista",
                "Backend", "3000000000", false);
        long idSinEmpresa = insertarTalento("sinempresa", "Sin Empresa", null, "Soporte",
                "Backend", "3200000000", true);
        insertarTalento("espacios", "Empresa con Espacios", "  Beta  ", "Soporte",
                "Backend", "3200000001", true);

        long idTribu = jdbc.queryForObject(
                "INSERT INTO tribu (codigo, nombre) VALUES ('FLT-01', 'Tribu filtros') RETURNING id_tribu",
                Long.class);
        long idCelula = jdbc.queryForObject(
                """
                INSERT INTO celula (nombre, id_lider, id_tribu, talento_requerido)
                VALUES ('Célula filtros', ?, ?, 5)
                RETURNING id_celula
                """,
                Long.class, idLider, idTribu);

        // 33.336 se muestra como 33.34 con dos decimales.
        insertarOcupacion(idCelula, idAna, 101L, 33.336);
        insertarOcupacion(idCelula, idAndres, 102L, 50.0);
        insertarOcupacion(idCelula, idBeatriz, 103L, 100.0);
        insertarOcupacion(idCelula, idSinEmpresa, 104L, 0.0);
    }

    @Test
    void busqueda_contieneSinMayusculasNiTildesEnVariosCampos() {
        assertThat(buscar(new TalentoFiltro("MARIA", null, null, null, null, null)))
                .extracting(TalentoResponse::id)
                .containsExactly(idAna);

        assertThat(buscar(new TalentoFiltro("andres", null, null, null, null, null)))
                .extracting(TalentoResponse::id)
                .containsExactly(idAndres);

        assertThat(buscar(new TalentoFiltro("300999", null, null, null, null, null)))
                .extracting(TalentoResponse::id)
                .containsExactly(idAndres);

        assertThat(buscar(new TalentoFiltro("soporte", null, null, null, null, null)))
                .hasSize(2);

        assertThat(buscar(new TalentoFiltro("no existe", null, null, null, null, null)))
                .isEmpty();

        // Los talentos inactivos no aparecen aunque coincidan.
        assertThat(buscar(new TalentoFiltro("inactivo", null, null, null, null, null)))
                .isEmpty();
    }

    @Test
    void filtrosDistintos_seCombinanConAnd() {
        assertThat(buscar(new TalentoFiltro(null, "Acme", "Analista", null, null, null)))
                .extracting(TalentoResponse::id)
                .containsExactly(idAndres);

        assertThat(buscar(new TalentoFiltro(null, null, "Analista", "Backend", null, null)))
                .extracting(TalentoResponse::id)
                .containsExactly(idBeatriz);

        assertThat(buscar(new TalentoFiltro("beatriz", "Acme", "Analista", "Backend", null, null)))
                .isEmpty();
    }

    @Test
    void filtroEmpresa_ignoraMayusculasYTildes() {
        assertThat(buscar(new TalentoFiltro(null, "acme", null, null, null, null)))
                .extracting(TalentoResponse::id)
                .containsExactlyInAnyOrder(idAna, idAndres);

        assertThat(buscar(new TalentoFiltro(null, "BETA", null, null, null, null)))
                .hasSize(1);
    }

    @Test
    void rangoOcupacion_esInclusivoYComparaElValorRedondeadoADosDecimales() {
        // Ana tiene 33.336, que se muestra como 33.34.
        assertThat(buscar(new TalentoFiltro(null, null, null, null, 33.34, 33.34)))
                .extracting(TalentoResponse::id)
                .containsExactly(idAna);

        assertThat(buscar(new TalentoFiltro(null, null, null, null, null, 33.34)))
                .extracting(TalentoResponse::id)
                .contains(idAna);

        assertThat(buscar(new TalentoFiltro(null, null, null, null, 33.35, null)))
                .extracting(TalentoResponse::id)
                .doesNotContain(idAna);

        assertThat(buscar(new TalentoFiltro(null, null, null, null, 50.0, 100.0)))
                .extracting(TalentoResponse::id)
                .containsExactlyInAnyOrder(idAndres, idBeatriz);
    }

    @Test
    void paginadoYOrden_incluyenFiltrosYUsanListaBlanca() {
        Page<TalentoResponse> pagina = talentoService.getAllTalentos(
                PageRequest.of(0, 1, Sort.by(Sort.Direction.DESC, "nombre")),
                new TalentoFiltro("analista", null, null, null, null, null));

        assertThat(pagina.getTotalElements()).isEqualTo(2);
        assertThat(pagina.getContent()).hasSize(1);
        assertThat(pagina.getContent().get(0).nombre()).isEqualTo("Beatriz Pérez");

        // Un sort no permitido no debe romper ni inyectar SQL.
        Page<TalentoResponse> ordenInvalido = talentoService.getAllTalentos(
                PageRequest.of(0, 10, Sort.by("nombre; DROP TABLE talentos;--")),
                TalentoFiltro.vacio());
        assertThat(ordenInvalido.getContent())
                .extracting(TalentoResponse::id)
                .isSorted();

        // El tope de página se aplica también con filtros.
        Page<TalentoResponse> paginaGrande = talentoService.getAllTalentos(
                PageRequest.of(0, 100), TalentoFiltro.vacio());
        assertThat(paginaGrande.getSize()).isEqualTo(50);
    }

    @Test
    void listarEmpresas_devuelveValoresExistentesActivosDistintosYOrdenados() {
        assertThat(talentoService.listarEmpresas())
                .containsExactly("Acme", "Beta", "Globant");
    }

    @Test
    void validaRangoDeOcupacion() {
        assertThatThrownBy(() -> talentoService.getAllTalentos(
                PageRequest.of(0, 10),
                new TalentoFiltro(null, null, null, null, 80.0, 20.0)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("mínima no puede ser mayor");

        assertThatThrownBy(() -> talentoService.getAllTalentos(
                PageRequest.of(0, 10),
                new TalentoFiltro(null, null, null, null, -1.0, null)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("mayor o igual a 0");
    }

    @Test
    void controlador_aplicaFiltrosYDevuelve400ConParametrosInvalidos() throws Exception {
        mockMvc.perform(get("/api/talentos/paginado")
                        .param("q", "MARIA")
                        .param("empresa", "Acme")
                        .param("ocupacionMin", "33.34")
                        .param("ocupacionMax", "33.34"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].nombre").value("Ana María"));

        mockMvc.perform(get("/api/talentos/paginado")
                        .param("ocupacionMin", "80")
                        .param("ocupacionMax", "20"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "La ocupación mínima no puede ser mayor que la ocupación máxima."));

        mockMvc.perform(get("/api/talentos/paginado").param("ocupacionMin", "abc"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/talentos/filtros/empresas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value("Acme"))
                .andExpect(jsonPath("$[1]").value("Beta"))
                .andExpect(jsonPath("$[2]").value("Globant"));
    }

    private List<TalentoResponse> buscar(TalentoFiltro filtro) {
        return talentoService.getAllTalentos(PageRequest.of(0, 50), filtro).getContent();
    }

    private long insertarTalento(String usuario,
                                 String nombre,
                                 String empresa,
                                 String cargo,
                                 String rol,
                                 String celular,
                                 boolean activo) {
        return jdbc.queryForObject(
                """
                INSERT INTO talentos (usuario, nombre, empresa, cargo, rol, celular, activo)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                RETURNING id
                """,
                Long.class, usuario, nombre, empresa, cargo, rol, celular, activo);
    }

    private void insertarOcupacion(long idCelula, long idTalento, long planview, double porcentaje) {
        LocalDate hoy = LocalDate.now();
        long idIniciativa = jdbc.queryForObject(
                """
                INSERT INTO iniciativa (
                    planview, nombre, estado, personas, capacidad, descripcion,
                    seguimiento, fecha_inicio, fecha_fin, id_celula, id_talento,
                    activo, porcentaje_proyecto
                )
                VALUES (?, ?, 'En progreso', 1, 100, '', null,
                        CAST(? AS date), CAST(? AS date), ?, ?, true, 0)
                RETURNING id
                """,
                Long.class, planview, "Iniciativa " + planview,
                Date.valueOf(hoy.plusDays(10)), Date.valueOf(hoy.plusDays(20)),
                idCelula, idTalento);
        jdbc.update(
                """
                INSERT INTO detalle_iniciativa (
                    carga_real, porcentaje_participacion, id_iniciativa, id_talento
                )
                VALUES (0, ?, ?, ?)
                """,
                porcentaje, idIniciativa, idTalento);
    }
}
