package com.bcs.management.Service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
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

import com.bcs.management.DTO.Celula.CelulaResponse;
import com.bcs.management.DTO.Talento.TalentoResponse;
import com.bcs.management.Entity.Iniciativa;
import com.bcs.management.Repository.TalentoRepository;
import com.bcs.management.support.Postgres17TestSupport;

import jakarta.persistence.EntityManagerFactory;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class OcupacionParidadTest extends Postgres17TestSupport {

    private static final LocalDate HOY_FIJO = LocalDate.of(2026, 6, 15);

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private IniciativaService iniciativaService;

    @Autowired
    private DetalleService detalleService;

    @Autowired
    private TalentoService talentoService;

    @Autowired
    private CelulaService celulaService;

    @Autowired
    private TalentoRepository talentoRepository;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void avanceIniciativa_sqlCoincideConJava() {
        record Caso(LocalDate inicio, LocalDate fin, LocalDate hoy) {
        }

        List<Caso> casos = List.of(
                new Caso(LocalDate.of(2026, 6, 15), LocalDate.of(2026, 6, 25), HOY_FIJO),
                new Caso(LocalDate.of(2026, 6, 5), LocalDate.of(2026, 6, 25), HOY_FIJO),
                new Caso(LocalDate.of(2026, 6, 1), LocalDate.of(2026, 6, 15), HOY_FIJO),
                new Caso(LocalDate.of(2026, 6, 1), LocalDate.of(2026, 6, 10), HOY_FIJO),
                new Caso(LocalDate.of(2026, 6, 20), LocalDate.of(2026, 6, 30), HOY_FIJO),
                new Caso(LocalDate.of(2026, 6, 15), LocalDate.of(2026, 6, 15), HOY_FIJO),
                new Caso(LocalDate.of(2026, 6, 16), LocalDate.of(2026, 6, 10), HOY_FIJO),
                new Caso(null, LocalDate.of(2026, 6, 30), HOY_FIJO),
                new Caso(LocalDate.of(2026, 6, 1), null, HOY_FIJO));

        for (Caso caso : casos) {
            Iniciativa iniciativa = new Iniciativa();
            iniciativa.setFecha_inicio(caso.inicio());
            iniciativa.setFecha_fin(caso.fin());

            double javaEsperado = iniciativaService.calcularPorcentajeProyecto(iniciativa, caso.hoy());
            Double sql = jdbc.queryForObject(
                    "SELECT public.fn_avance_iniciativa(CAST(? AS date), CAST(? AS date), CAST(? AS date))",
                    Double.class,
                    fechaSql(caso.inicio()),
                    fechaSql(caso.fin()),
                    fechaSql(caso.hoy()));

            assertThat(sql)
                    .as("Caso inicio=%s fin=%s hoy=%s", caso.inicio(), caso.fin(), caso.hoy())
                    .isCloseTo(javaEsperado, within(1e-12));
        }
    }

    @Test
    void culminacionIniciativa_sqlCoincideConJava() {
        record Caso(String estado, String seguimiento, LocalDate inicio, LocalDate fin) {
        }

        List<Caso> casos = List.of(
                new Caso("Completada", null, HOY_FIJO, HOY_FIJO.plusDays(10)),
                new Caso("Completado", null, HOY_FIJO, HOY_FIJO.plusDays(10)),
                new Caso(" COMPLETADA ", null, HOY_FIJO, HOY_FIJO.plusDays(10)),
                new Caso("FINALIZADA", null, HOY_FIJO, HOY_FIJO.plusDays(10)),
                new Caso("En progreso", "completado", HOY_FIJO, HOY_FIJO.plusDays(10)),
                new Caso("En progreso", "En progreso", HOY_FIJO.minusDays(20), HOY_FIJO.minusDays(1)),
                new Caso("En progreso", null, HOY_FIJO, HOY_FIJO.plusDays(10)));

        for (Caso caso : casos) {
            Iniciativa iniciativa = new Iniciativa();
            iniciativa.setEstado(caso.estado());
            iniciativa.setSeguimiento(caso.seguimiento());
            iniciativa.setFecha_inicio(caso.inicio());
            iniciativa.setFecha_fin(caso.fin());

            boolean javaEsperado = iniciativaService.estaCulminada(iniciativa, HOY_FIJO);
            Boolean sql = jdbc.queryForObject(
                    """
                    SELECT public.fn_esta_culminada(
                        ?, ?, CAST(? AS date), CAST(? AS date), CAST(? AS date)
                    )
                    """,
                    Boolean.class,
                    caso.estado(),
                    caso.seguimiento(),
                    fechaSql(caso.inicio()),
                    fechaSql(caso.fin()),
                    fechaSql(HOY_FIJO));

            assertThat(sql).as("Caso estado=%s seguimiento=%s", caso.estado(), caso.seguimiento())
                    .isEqualTo(javaEsperado);
        }
    }

    @Test
    void ocupacionTalento_sqlCoincideConJavaEIgnoraIniciativasEliminadas() {
        long idTalento = insertarTalento("paridad_ocupacion");
        long idTribu = insertarTribu("PAR-01");
        long idCelula = insertarCelula(idTalento, idTribu, "Célula paridad");

        // Aporte esperado: 40 % * (1 - 0.5) = 20.
        long activaEnProgreso = insertarIniciativa(
                idCelula, idTalento, 1L, "En progreso", null,
                LocalDate.of(2026, 6, 5), LocalDate.of(2026, 6, 25), true);
        insertarDetalle(activaEnProgreso, idTalento, 40.0);

        // Culminada por estado: aporta 0.
        long completada = insertarIniciativa(
                idCelula, idTalento, 2L, "Completada", null,
                LocalDate.of(2026, 6, 5), LocalDate.of(2026, 6, 25), true);
        insertarDetalle(completada, idTalento, 30.0);

        // Culminada por avance 100 %: aporta 0.
        long porAvance = insertarIniciativa(
                idCelula, idTalento, 3L, "En progreso", null,
                LocalDate.of(2026, 6, 1), LocalDate.of(2026, 6, 10), true);
        insertarDetalle(porAvance, idTalento, 10.0);

        // Culminada por seguimiento completado: aporta 0.
        long porSeguimiento = insertarIniciativa(
                idCelula, idTalento, 4L, "En progreso", "completado",
                LocalDate.of(2026, 6, 15), LocalDate.of(2026, 6, 25), true);
        insertarDetalle(porSeguimiento, idTalento, 15.0);

        // Eliminada (soft delete): no debe sumar aunque su avance sea 0.
        long eliminada = insertarIniciativa(
                idCelula, idTalento, 5L, "En progreso", null,
                LocalDate.of(2026, 6, 15), LocalDate.of(2026, 6, 25), false);
        insertarDetalle(eliminada, idTalento, 50.0);

        double javaEsperado = detalleService.calcularOcupacion(idTalento, HOY_FIJO);
        Double sql = jdbc.queryForObject(
                "SELECT public.fn_ocupacion_talento(?, CAST(? AS date))",
                Double.class,
                idTalento,
                fechaSql(HOY_FIJO));
        Map<Long, Double> proyeccion = talentoRepository
                .calcularOcupaciones(List.of(idTalento), HOY_FIJO)
                .stream()
                .collect(Collectors.toMap(
                        p -> p.getIdTalento(),
                        p -> p.getOcupacion()));

        assertThat(javaEsperado).isCloseTo(20.0, within(1e-9));
        assertThat(sql).isCloseTo(javaEsperado, within(1e-9));
        assertThat(proyeccion.get(idTalento)).isCloseTo(javaEsperado, within(1e-9));
    }

    @Test
    void listadoTalentos_usaOcupacionSqlSinNMasUno() {
        LocalDate hoy = LocalDate.now();
        long idTalento = insertarTalento("n_mas_uno_1");
        long idTribu = insertarTribu("NM-01");
        long idCelula = insertarCelula(idTalento, idTribu, "Célula N+1");
        long idIniciativa = insertarIniciativa(
                idCelula, idTalento, 10L, "En progreso", null,
                hoy.minusDays(5), hoy.plusDays(5), true);
        insertarDetalle(idIniciativa, idTalento, 50.0);

        SessionFactory sessionFactory = entityManagerFactory.unwrap(SessionFactory.class);
        Statistics estadisticas = sessionFactory.getStatistics();
        estadisticas.clear();

        List<TalentoResponse> talentos = talentoService.getAllTalentos();

        assertThat(talentos).hasSize(1);
        assertThat(talentos.get(0).ocupacion()).isCloseTo(25.0, within(1e-9));
        assertThat(estadisticas.getPrepareStatementCount()).isLessThanOrEqualTo(2);
    }

    @Test
    void listadoCelulas_ordenaConListaBlancaSinJpaSortUnsafe() {
        long idLider = insertarTalento("lider_celulas");
        long idTribu = insertarTribu("CEL-01");
        long primera = insertarCelula(idLider, idTribu, "Beta");
        long segunda = insertarCelula(idLider, idTribu, "Alfa");

        Page<CelulaResponse> porIdDesc = celulaService.getAllCelulas(
                PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "id_celula")));
        assertThat(porIdDesc.getContent())
                .extracting(CelulaResponse::id_celula)
                .containsExactly(segunda, primera);

        Page<CelulaResponse> porNombreAsc = celulaService.getAllCelulas(
                PageRequest.of(0, 10, Sort.by(Sort.Direction.ASC, "nombre")));
        assertThat(porNombreAsc.getContent())
                .extracting(CelulaResponse::nombre)
                .containsExactly("Alfa", "Beta");

        Page<CelulaResponse> ordenInvalido = celulaService.getAllCelulas(
                PageRequest.of(0, 100, Sort.by("nombre; DROP TABLE celula;--")));
        assertThat(ordenInvalido.getContent())
                .extracting(CelulaResponse::id_celula)
                .containsExactly(primera, segunda);
        assertThat(ordenInvalido.getSize()).isEqualTo(50);
    }

    @Test
    void controlador_limitaElTamanoDePaginaA50() throws Exception {
        mockMvc.perform(get("/api/talentos/paginado")
                        .param("page", "0")
                        .param("size", "100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size").value(50));

        mockMvc.perform(get("/api/celula/paginado")
                        .param("page", "0")
                        .param("size", "100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size").value(50));
    }

    @Test
    void extensionUnaccent_normalizaMayusculasYTildes() {
        String normalizado = jdbc.queryForObject(
                "SELECT public.fn_normalizar_texto(?)", String.class, "Árbol Ñandú");

        assertThat(normalizado).isEqualTo("arbol nandu");
    }

    private Date fechaSql(LocalDate fecha) {
        return fecha == null ? null : Date.valueOf(fecha);
    }

    private long insertarTalento(String usuario) {
        return jdbc.queryForObject(
                "INSERT INTO talentos (nombre, usuario, empresa) VALUES (?, ?, ?) RETURNING id",
                Long.class, "Talento " + usuario, usuario, "ACME");
    }

    private long insertarTribu(String codigo) {
        return jdbc.queryForObject(
                "INSERT INTO tribu (codigo, nombre) VALUES (?, ?) RETURNING id_tribu",
                Long.class, codigo, "Tribu " + codigo);
    }

    private long insertarCelula(long idLider, long idTribu, String nombre) {
        return jdbc.queryForObject(
                """
                INSERT INTO celula (nombre, id_lider, id_tribu, talento_requerido)
                VALUES (?, ?, ?, 5)
                RETURNING id_celula
                """,
                Long.class, nombre, idLider, idTribu);
    }

    private long insertarIniciativa(long idCelula,
                                    long idTalento,
                                    long planview,
                                    String estado,
                                    String seguimiento,
                                    LocalDate inicio,
                                    LocalDate fin,
                                    boolean activo) {
        return jdbc.queryForObject(
                """
                INSERT INTO iniciativa (
                    planview, nombre, estado, personas, capacidad, descripcion,
                    seguimiento, fecha_inicio, fecha_fin, id_celula, id_talento,
                    activo, porcentaje_proyecto
                )
                VALUES (?, ?, ?, 1, 100, '', ?, CAST(? AS date), CAST(? AS date), ?, ?, ?, 0)
                RETURNING id
                """,
                Long.class,
                planview,
                "Iniciativa " + planview,
                estado,
                seguimiento,
                Date.valueOf(inicio),
                Date.valueOf(fin),
                idCelula,
                idTalento,
                activo);
    }

    private void insertarDetalle(long idIniciativa, long idTalento, double porcentaje) {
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
