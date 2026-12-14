package com.bcs.management.Seeder;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import com.bcs.management.DTO.Celula.CelulaRequest;
import com.bcs.management.DTO.CelulaEstratega.C_EstrategaRequest;
import com.bcs.management.DTO.Detalle.DetalleRequest;
import com.bcs.management.DTO.Especialidad.EspecialidadRequest;
import com.bcs.management.DTO.Iniciativa.IniciativaRequest;
import com.bcs.management.DTO.Soporte.SoporteRequest;
import com.bcs.management.DTO.Talento.TalentoRequest;
import com.bcs.management.DTO.TalentoCelula.TalentoCelulaRequest;
import com.bcs.management.DTO.TalentoEspecialidad.TalentoEspecialRequest;
import com.bcs.management.DTO.Tribu.TribuRequest;
import com.bcs.management.DTO.TribuFacilitador.TribuFacilRequest;
import com.bcs.management.Entity.CatalogoOpcion;
import com.bcs.management.Entity.Celula;
import com.bcs.management.Entity.CelulaEstrategas;
import com.bcs.management.Entity.DetalleIniciativa;
import com.bcs.management.Entity.Especialidad;
import com.bcs.management.Entity.Iniciativa;
import com.bcs.management.Entity.Soporte;
import com.bcs.management.Entity.Talento;
import com.bcs.management.Entity.TalentoCelula;
import com.bcs.management.Entity.TalentoEspecialidad;
import com.bcs.management.Entity.TipoCatalogo;
import com.bcs.management.Entity.Tribu;
import com.bcs.management.Entity.TribuFacilitadores;
import com.bcs.management.Repository.CatalogoOpcionRepository;
import com.bcs.management.Repository.CelulaEstrategasRepository;
import com.bcs.management.Repository.CelulaRepository;
import com.bcs.management.Repository.DetalleRepository;
import com.bcs.management.Repository.EspecialidadRepository;
import com.bcs.management.Repository.IniciativaRepository;
import com.bcs.management.Repository.SoporteRepository;
import com.bcs.management.Repository.TalentoCelulaRepository;
import com.bcs.management.Repository.TalentoEspecialidadRepository;
import com.bcs.management.Repository.TalentoRepository;
import com.bcs.management.Repository.TribuFacilitadoresRepository;
import com.bcs.management.Repository.TribuRepository;
import com.bcs.management.Service.IniciativaService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.datafaker.Faker;

/**
 * Siembra datos de demostración para el perfil dev.
 *
 * <p>Reglas que se respetan para que los datos sean coherentes con las entidades
 * y con las validaciones de los servicios:</p>
 * <ul>
 *   <li>Usuario de talento único (unique global) y nombre obligatorio.</li>
 *   <li>Los talentos se reparten entre varias empresas (ver {@link #EMPRESAS}),
 *       de forma rotativa, de modo que cada empresa tenga talentos con
 *       distintos roles (líderes, admin y colaboradores).</li>
 *   <li>Código de tribu único y planview de iniciativa único.</li>
 *   <li>Una célula no repite talento y no supera su {@code talentoRequerido}.</li>
 *   <li>Una iniciativa no repite talento y no supera su {@code personas}.</li>
 *   <li>La suma de porcentajes por talento en iniciativas no culminadas nunca
 *       supera 100 %.</li>
 *   <li>Los pares de las tablas puente (talento-célula, célula-estratega,
 *       tribu-facilitador, talento-especialidad, iniciativa-talento) son únicos.</li>
 *   <li>Un talento no tiene dos soportes con fechas solapadas.</li>
 * </ul>
 *
 * <p>La siembra es aditiva: si una tabla ya tiene datos se reutiliza y solo se
 * completan las tablas vacías. Así se puede arrancar sobre una base existente
 * sin duplicar registros.</p>
 */
@Slf4j
@Component
@Profile("dev")
@RequiredArgsConstructor
public class DatabaseSeeder implements CommandLineRunner {

    private static final int TOTAL_TALENTOS = 20;
    private static final int TOTAL_TRIBUS = 3;
    private static final int MIEMBROS_POR_CELULA = 3;
    private static final int INICIATIVAS_POR_CELULA = 2;
    private static final int TALENTOS_POR_INICIATIVA = 3;
    private static final long PLANVIEW_INICIAL = 100_500L;

    /** Empresas a las que pertenecen los talentos sembrados. */
    private static final String[] EMPRESAS = {
        "BCS", "Nexus Tech", "Andina Software", "Cloud Partners", "DataWorks"
    };

    /** Valores iniciales de los catálogos cuando aún no existen opciones. */
    private static final Map<TipoCatalogo, List<String>> CATALOGOS_INICIALES = Map.of(
        TipoCatalogo.CARGO, List.of(
            "APRENDIZ", "JUNIOR", "SEMISENIOR", "SENIOR", "LIDER",
            "Desarrollador Backend", "Desarrollador Frontend", "Arquitecto Cloud",
            "Analista QA", "Scrum Master", "Tech Lead"
        ),
        TipoCatalogo.ROL, List.of(
            "SCRUM_MASTER", "PRODUCT_OWNER", "LIDER_TECNICO", "DESARROLLADOR",
            "QA", "ANALISTA_DE_NEGOCIO", "LIDER", "ADMIN", "COLABORADOR"
        ),
        TipoCatalogo.ESTADO_INICIATIVA, List.of(
            "Nueva", "En progreso", "Completada", "Detenida"
        )
    );

    private final CatalogoOpcionRepository catalogoRepository;
    private final TalentoRepository talentoRepository;
    private final TribuRepository tribuRepository;
    private final CelulaRepository celulaRepository;
    private final TalentoCelulaRepository talentoCelulaRepository;
    private final IniciativaRepository iniciativaRepository;
    private final DetalleRepository detalleRepository;
    private final EspecialidadRepository especialidadRepository;
    private final TalentoEspecialidadRepository talentoEspecialidadRepository;
    private final CelulaEstrategasRepository celulaEstrategasRepository;
    private final TribuFacilitadoresRepository tribuFacilitadoresRepository;
    private final SoporteRepository soporteRepository;
    private final IniciativaService iniciativaService;

    @Override
    @Transactional
    public void run(String... args) {
        log.info("Iniciando siembra de la base de datos...");
        Faker faker = new Faker(Locale.of("es", "CO"));

        // 0. Catálogos editables (cargos, roles y estados de iniciativa).
        sembrarCatalogos();

        // 1. Núcleo organizacional: talentos -> tribus -> células -> iniciativas.
        List<Talento> talentos = sembrarTalentos(faker);
        List<Tribu> tribus = sembrarTribus(talentos);
        List<Celula> celulas = sembrarCelulas(tribus, talentos);
        sembrarTalentoCelula(celulas, talentos);
        List<Iniciativa> iniciativas = sembrarIniciativas(celulas, talentos, faker);
        sembrarDetalles(iniciativas, talentos);

        // 2. Entidades complementarias.
        List<Especialidad> especialidades = sembrarEspecialidades();
        sembrarTalentoEspecialidad(talentos, especialidades);
        sembrarCelulaEstrategas(celulas, talentos);
        sembrarTribuFacilitadores(tribus, talentos);
        sembrarSoportes(talentos);

        // 3. La ocupación almacenada debe reflejar los detalles sembrados.
        recalcularOcupacion(talentos);

        registrarResumen();
    }


    private void sembrarCatalogos() {
        for (Map.Entry<TipoCatalogo, List<String>> entry : CATALOGOS_INICIALES.entrySet()) {
            TipoCatalogo tipo = entry.getKey();
            if (!catalogoRepository.existsByTipo(tipo)) {
                int orden = 0;
                for (String valor : entry.getValue()) {
                    guardarOpcionCatalogoSiFalta(tipo, valor, orden++);
                }
            }
        }

        // Migra valores ya guardados en entidades para que aparezcan como opciones.
        for (Talento talento : talentoRepository.findAll()) {
            guardarOpcionCatalogoSiFalta(TipoCatalogo.CARGO, talento.getCargo(), null);
            guardarOpcionCatalogoSiFalta(TipoCatalogo.ROL, talento.getRol(), null);
        }
        for (Iniciativa iniciativa : iniciativaRepository.findAll()) {
            guardarOpcionCatalogoSiFalta(
                    TipoCatalogo.ESTADO_INICIATIVA, iniciativa.getEstado(), null);
        }
        for (TalentoCelula talentoCelula : talentoCelulaRepository.findAll()) {
            guardarOpcionCatalogoSiFalta(
                    TipoCatalogo.ROL, talentoCelula.getRolCelula(), null);
        }

        log.info("Catálogo de opciones disponible: {} opciones.", catalogoRepository.count());
    }

    private void guardarOpcionCatalogoSiFalta(TipoCatalogo tipo, String valor, Integer orden) {
        if (valor == null || valor.isBlank()) {
            return;
        }
        String normalizado = valor.trim();
        if (catalogoRepository.existsByTipoAndValorIgnoreCase(tipo, normalizado)) {
            return;
        }
        CatalogoOpcion opcion = new CatalogoOpcion();
        opcion.setTipo(tipo);
        opcion.setValor(normalizado);
        opcion.setOrden(orden != null ? orden : catalogoRepository.maxOrden(tipo) + 1);
        opcion.setActivo(true);
        catalogoRepository.saveAndFlush(opcion);
    }

    private List<String> valoresCatalogo(TipoCatalogo tipo) {
        return catalogoRepository.findByTipoOrderByOrdenAscValorAsc(tipo).stream()
                .map(CatalogoOpcion::getValor)
                .toList();
    }

    private List<Talento> sembrarTalentos(Faker faker) {
        if (talentoRepository.count() > 0) {
            log.info("Talentos ya presentes ({}). Se reutilizan.", talentoRepository.count());
            return talentoRepository.findAll();
        }

        List<String> cargos = valoresCatalogo(TipoCatalogo.CARGO);
        List<String> roles = valoresCatalogo(TipoCatalogo.ROL);
        if (cargos.isEmpty() || roles.isEmpty()) {
            log.warn("No hay opciones de cargo o rol en el catálogo. Se omite la siembra de talentos.");
            return List.of();
        }

        List<Talento> talentos = new ArrayList<>();
        Map<String, Integer> talentosPorEmpresa = new TreeMap<>();

        for (int i = 0; i < TOTAL_TALENTOS; i++) {
            String rol = roles.get(i % roles.size());

            // Reparto rotativo: cada empresa recibe talentos de todos los roles.
            String empresa = EMPRESAS[i % EMPRESAS.length];

            TalentoRequest request = new TalentoRequest(
                    String.format("talento%02d", i + 1),
                    faker.name().fullName(),
                    empresa,
                    faker.phoneNumber().cellPhone().replaceAll("\\D+", ""),
                    cargos.get(i % cargos.size()),
                    rol
            );

            Talento talento = request.toEntity();
            talento.setActivo(true);
            talento.setOcupacion(0.0);
            talentos.add(talentoRepository.saveAndFlush(talento));
            talentosPorEmpresa.merge(empresa, 1, Integer::sum);
        }

        log.info("Talentos creados: {} en {} empresas {}",
                talentos.size(), talentosPorEmpresa.size(), talentosPorEmpresa);
        return talentos;
    }

    private List<Tribu> sembrarTribus(List<Talento> talentos) {
        if (tribuRepository.count() > 0) {
            return tribuRepository.findAll();
        }
        if (talentos.isEmpty()) {
            log.warn("No hay talentos para asignar como líderes de tribu. Se omite la siembra de tribus.");
            return List.of();
        }

        String[] nombres = {
            "Tribu Canales Digitales", "Tribu Core Financiero", "Tribu Datos e Inteligencia"
        };
        String[] codigos = {"TRI-DIG", "TRI-COR", "TRI-DAT"};

        List<Tribu> tribus = new ArrayList<>();
        for (int i = 0; i < TOTAL_TRIBUS; i++) {
            Talento lider = talentos.get(i % talentos.size());

            TribuRequest request = new TribuRequest(nombres[i], lider.getId(), codigos[i]);
            Tribu tribu = request.toEntity();
            tribu.setLider(lider);
            tribus.add(tribuRepository.saveAndFlush(tribu));
        }

        log.info("Tribus creadas: {}", tribus.size());
        return tribus;
    }

    private List<Celula> sembrarCelulas(List<Tribu> tribus, List<Talento> talentos) {
        if (celulaRepository.count() > 0) {
            return celulaRepository.findAll();
        }
        if (tribus.isEmpty() || talentos.isEmpty()) {
            log.warn("Faltan tribus o talentos para sembrar células. Se omite.");
            return List.of();
        }

        String[] nombres = {
            "Célula App Móvil", "Célula Portal Web",
            "Célula Pagos y Transferencias", "Célula Créditos",
            "Célula Analítica Avanzada", "Célula Gobierno de Datos"
        };

        List<Celula> celulas = new ArrayList<>();
        for (int i = 0; i < nombres.length; i++) {
            Tribu tribu = tribus.get(i % tribus.size());
            // Los talentos 3..8 son los líderes de célula (0..2 lideran tribus).
            Talento lider = talentos.get((3 + i) % talentos.size());

            CelulaRequest request = new CelulaRequest(
                    nombres[i],
                    lider.getId(),
                    tribu.getId_tribu(),
                    MIEMBROS_POR_CELULA
            );

            Celula celula = request.toEntity();
            celula.setId_Lider(lider);
            celula.setTribu(tribu);
            celulas.add(celulaRepository.saveAndFlush(celula));
        }

        log.info("Células creadas: {}", celulas.size());
        return celulas;
    }

    private void sembrarTalentoCelula(List<Celula> celulas, List<Talento> talentos) {
        if (talentoCelulaRepository.count() > 0) {
            return;
        }
        if (celulas.isEmpty() || talentos.isEmpty()) {
            return;
        }

        List<String> roles = valoresCatalogo(TipoCatalogo.ROL);
        if (roles.isEmpty()) {
            log.warn("No hay roles en el catálogo para sembrar integrantes de célula. Se omite.");
            return;
        }

        int cursor = 0;
        for (int i = 0; i < celulas.size(); i++) {
            Celula celula = celulas.get(i);
            List<Talento> miembros = seleccionarMiembros(celula, talentos, cursor);
            cursor += MIEMBROS_POR_CELULA;

            int posicion = 0;
            for (Talento miembro : miembros) {
                String rol = roles.get((i + posicion) % roles.size());

                TalentoCelulaRequest request = new TalentoCelulaRequest(
                        celula.getId_celula(),
                        miembro.getId(),
                        rol
                );

                TalentoCelula relacion = request.toEntity();
                relacion.setCelula(celula);
                relacion.setTalento(miembro);
                talentoCelulaRepository.saveAndFlush(relacion);
                posicion++;
            }
        }
    }

    /**
     * Devuelve exactamente los miembros de una célula: su líder más los
     * siguientes talentos del listado, sin repetir y sin superar el cupo.
     */
    private List<Talento> seleccionarMiembros(Celula celula, List<Talento> talentos, int offset) {
        int requerido = Math.max(1, celula.getTalentoRequerido());
        LinkedHashSet<Talento> miembros = new LinkedHashSet<>();

        if (celula.getId_Lider() != null) {
            miembros.add(celula.getId_Lider());
        }

        int cursor = offset;
        int intentos = 0;
        while (miembros.size() < requerido
                && miembros.size() < talentos.size()
                && intentos < talentos.size() * 2) {
            miembros.add(talentos.get(Math.floorMod(cursor, talentos.size())));
            cursor++;
            intentos++;
        }

        return new ArrayList<>(miembros);
    }

    private List<Iniciativa> sembrarIniciativas(List<Celula> celulas, List<Talento> talentos, Faker faker) {
        if (iniciativaRepository.count() > 0) {
            return iniciativaRepository.findAll();
        }
        if (celulas.isEmpty() || talentos.isEmpty()) {
            log.warn("Faltan células o talentos para sembrar iniciativas. Se omite.");
            return List.of();
        }

        List<String> estados = valoresCatalogo(TipoCatalogo.ESTADO_INICIATIVA);
        if (estados.isEmpty()) {
            estados = List.of("Nueva");
        }
        LocalDate hoy = LocalDate.now();
        long planview = PLANVIEW_INICIAL;
        int indice = 0;

        List<Iniciativa> iniciativas = new ArrayList<>();
        for (Celula celula : celulas) {
            for (int k = 0; k < INICIATIVAS_POR_CELULA; k++) {
                planview++;
                String estado = estados.get(indice % estados.size());
                boolean finalizada = "Completada".equalsIgnoreCase(estado);

                // Las finalizadas quedan en el pasado (avance 100 %); el resto,
                // con fecha fin futura para que sigan activas.
                LocalDate inicio = finalizada
                        ? hoy.minusDays(120L + indice)
                        : hoy.minusDays(30L + indice);
                LocalDate fin = finalizada
                        ? hoy.minusDays(20L + indice)
                        : hoy.plusDays(60L + indice);

                Talento responsable = celula.getId_Lider() != null
                        ? celula.getId_Lider()
                        : talentos.get(indice % talentos.size());

                IniciativaRequest request = new IniciativaRequest(
                        planview,
                        "Iniciativa " + faker.commerce().productName(),
                        estado,
                        TALENTOS_POR_INICIATIVA,
                        100,
                        faker.lorem().sentence(10),
                        finalizada ? "Completada" : "Avance acorde al cronograma del sprint.",
                        inicio,
                        fin,
                        responsable.getId(),
                        celula.getId_celula()
                );

                Iniciativa iniciativa = request.toEntity();
                iniciativa.setTalento(responsable);
                iniciativa.setCelula(celula);
                iniciativa.setPorcentaje_proyecto(
                        iniciativaService.calcularPorcentajeProyecto(iniciativa));
                iniciativas.add(iniciativaRepository.saveAndFlush(iniciativa));
                indice++;
            }
        }

        log.info("Iniciativas creadas: {}", iniciativas.size());
        return iniciativas;
    }

    /**
     * Reparte 40/35/25 % (100 % por iniciativa) entre los tres talentos con
     * menor carga. Con 12 iniciativas y 20 talentos ningún talento supera el
     * 80 %, por debajo del límite de 100 % que valida {@code DetalleService}.
     */
    private void sembrarDetalles(List<Iniciativa> iniciativas, List<Talento> talentos) {
        if (detalleRepository.count() > 0) {
            return;
        }
        if (iniciativas.isEmpty() || talentos.size() < TALENTOS_POR_INICIATIVA) {
            log.warn("Faltan iniciativas o talentos para sembrar detalles. Se omite.");
            return;
        }

        Map<Long, Double> cargaPorTalento = new HashMap<>();
        talentos.forEach(talento -> cargaPorTalento.put(talento.getId(), 0.0));

        double[] porcentajes = {40.0, 35.0, 25.0};
        int totalDetalles = 0;

        for (Iniciativa iniciativa : iniciativas) {
            List<Talento> ordenados = new ArrayList<>(talentos);
            ordenados.sort(Comparator.comparingDouble(
                    talento -> cargaPorTalento.getOrDefault(talento.getId(), 0.0)));

            List<Talento> seleccionados = ordenados.subList(0, TALENTOS_POR_INICIATIVA);
            double avance = iniciativaService.calcularPorcentajeProyecto(iniciativa);
            boolean culminada = iniciativaService.estaCulminada(iniciativa);

            for (int m = 0; m < seleccionados.size(); m++) {
                Talento talento = seleccionados.get(m);
                double porcentaje = porcentajes[m];
                double cargaReal = culminada ? 0.0 : porcentaje * (1 - avance);

                DetalleRequest request = new DetalleRequest(
                        iniciativa.getPlanview(),
                        talento.getId(),
                        porcentaje
                );

                DetalleIniciativa detalle = request.toEntity();
                detalle.setIniciativa(iniciativa);
                detalle.setTalento(talento);
                detalle.setCarga_real(cargaReal);
                detalleRepository.saveAndFlush(detalle);

                cargaPorTalento.merge(talento.getId(), porcentaje, Double::sum);
                totalDetalles++;
            }
        }

        log.info("Detalles de iniciativa creados: {}", totalDetalles);
    }

    // =========================================================================
    // Entidades complementarias
    // =========================================================================

    private List<Especialidad> sembrarEspecialidades() {
        if (especialidadRepository.count() > 0) {
            return especialidadRepository.findAll();
        }

        String[][] datos = {
            {"Backend Java", "Desarrollo"},
            {"Frontend Angular", "Desarrollo"},
            {"Cloud AWS", "Infraestructura"},
            {"Calidad de Software", "Calidad"},
            {"Analítica de Datos", "Datos"},
            {"Gestión Ágil", "Gestión"}
        };

        List<Especialidad> especialidades = new ArrayList<>();
        for (String[] dato : datos) {
            Especialidad especialidad = new EspecialidadRequest(dato[0], dato[1]).toEntity();
            especialidades.add(especialidadRepository.saveAndFlush(especialidad));
        }

        log.info("Especialidades creadas: {}", especialidades.size());
        return especialidades;
    }

    private void sembrarTalentoEspecialidad(List<Talento> talentos, List<Especialidad> especialidades) {
        if (talentoEspecialidadRepository.count() > 0) {
            return;
        }
        if (talentos.isEmpty() || especialidades.isEmpty()) {
            return;
        }

        int total = 0;
        for (int i = 0; i < talentos.size(); i++) {
            Talento talento = talentos.get(i);
            Especialidad principal = especialidades.get(i % especialidades.size());
            guardarTalentoEspecialidad(talento, principal);
            total++;

            // Algunos talentos tienen una segunda especialidad distinta.
            if (i % 4 == 0 && especialidades.size() > 2) {
                Especialidad secundaria = especialidades.get((i + 2) % especialidades.size());
                guardarTalentoEspecialidad(talento, secundaria);
                total++;
            }
        }

        log.info("Asignaciones talento-especialidad creadas: {}", total);
    }

    private void guardarTalentoEspecialidad(Talento talento, Especialidad especialidad) {
        TalentoEspecialidad entidad = new TalentoEspecialRequest(
                talento.getId(),
                especialidad.getId()
        ).toEntity(talento, especialidad);
        talentoEspecialidadRepository.saveAndFlush(entidad);
    }

    private void sembrarCelulaEstrategas(List<Celula> celulas, List<Talento> talentos) {
        if (celulaEstrategasRepository.count() > 0) {
            return;
        }
        if (celulas.isEmpty() || talentos.isEmpty()) {
            return;
        }

        for (int i = 0; i < celulas.size(); i++) {
            Celula celula = celulas.get(i);
            Talento estratega = talentoDistintoDe(talentos, celula.getId_Lider(), i + 1);

            CelulaEstrategas entidad = new C_EstrategaRequest(
                    celula.getId_celula(),
                    estratega.getId()
            ).toEntity(celula, estratega);
            celulaEstrategasRepository.saveAndFlush(entidad);
        }

        log.info("Asignaciones célula-estratega creadas: {}", celulas.size());
    }

    private void sembrarTribuFacilitadores(List<Tribu> tribus, List<Talento> talentos) {
        if (tribuFacilitadoresRepository.count() > 0) {
            return;
        }
        if (tribus.isEmpty() || talentos.isEmpty()) {
            return;
        }

        for (int i = 0; i < tribus.size(); i++) {
            Tribu tribu = tribus.get(i);
            Talento facilitador = talentoDistintoDe(talentos, tribu.getLider(), i + 2);

            TribuFacilitadores entidad = new TribuFacilRequest(
                    tribu.getId_tribu(),
                    facilitador.getId()
            ).toEntity(tribu, facilitador);
            tribuFacilitadoresRepository.saveAndFlush(entidad);
        }

        log.info("Asignaciones tribu-facilitador creadas: {}", tribus.size());
    }

    /**
     * Un soporte por talento y con fechas futuras distintas, de modo que no
     * existan solapamientos para el mismo talento.
     */
    private void sembrarSoportes(List<Talento> talentos) {
        if (soporteRepository.count() > 0) {
            return;
        }
        if (talentos.isEmpty()) {
            return;
        }

        LocalDate hoy = LocalDate.now();
        int cantidad = Math.min(6, talentos.size());

        for (int i = 0; i < cantidad; i++) {
            Talento talento = talentos.get((9 + i) % talentos.size());
            LocalDate inicio = hoy.plusDays(10L + (long) i * 7L);
            LocalDate fin = inicio.plusDays(15);

            Soporte soporte = new SoporteRequest(inicio, fin, talento.getId()).toEntity();
            soporte.setTalento(talento);
            soporteRepository.saveAndFlush(soporte);
        }

        log.info("Soportes creados: {}", cantidad);
    }

    private Talento talentoDistintoDe(List<Talento> talentos, Talento excluido, int offset) {
        Long idExcluido = excluido != null ? excluido.getId() : null;

        for (int i = 0; i < talentos.size(); i++) {
            Talento candidato = talentos.get(Math.floorMod(offset + i, talentos.size()));
            if (idExcluido == null || !idExcluido.equals(candidato.getId())) {
                return candidato;
            }
        }

        return talentos.get(0);
    }

    /**
     * Replica el cálculo de {@code DetalleService.calcularOcupacion}: suma la
     * carga real de los detalles activos (las iniciativas culminadas aportan 0).
     */
    private void recalcularOcupacion(List<Talento> talentos) {
        if (talentos.isEmpty() || detalleRepository.count() == 0) {
            return;
        }

        Map<Long, Double> cargaPorTalento = new HashMap<>();
        for (DetalleIniciativa detalle : detalleRepository.findAll()) {
            double avance = iniciativaService.calcularPorcentajeProyecto(detalle.getIniciativa());
            double carga = iniciativaService.estaCulminada(detalle.getIniciativa())
                    ? 0.0
                    : detalle.getPorcentaje_participacion() * (1 - avance);
            cargaPorTalento.merge(detalle.getTalento().getId(), carga, Double::sum);
        }

        for (Talento talento : talentos) {
            double ocupacion = cargaPorTalento.getOrDefault(talento.getId(), 0.0);
            if (talento.getOcupacion() == null
                    || Math.abs(talento.getOcupacion() - ocupacion) > 0.001) {
                talento.setOcupacion(ocupacion);
                talentoRepository.save(talento);
            }
        }
    }

    private void registrarResumen() {
        log.info("Siembra finalizada: {} talentos, {} tribus, {} células, {} asignaciones talento-célula, "
                        + "{} especialidades, {} asignaciones talento-especialidad, {} asignaciones célula-estratega, "
                        + "{} asignaciones tribu-facilitador, {} iniciativas, {} detalles y {} soportes.",
                talentoRepository.count(),
                tribuRepository.count(),
                celulaRepository.count(),
                talentoCelulaRepository.count(),
                especialidadRepository.count(),
                talentoEspecialidadRepository.count(),
                celulaEstrategasRepository.count(),
                tribuFacilitadoresRepository.count(),
                iniciativaRepository.count(),
                detalleRepository.count(),
                soporteRepository.count());
    }
}