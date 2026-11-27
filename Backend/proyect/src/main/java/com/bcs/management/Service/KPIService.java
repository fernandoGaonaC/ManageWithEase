package com.bcs.management.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bcs.management.DTO.Celula.CelulaResponse;
import com.bcs.management.DTO.CelulaConteoDTO;
import com.bcs.management.DTO.Iniciativa.IniciativaResponse;
import com.bcs.management.DTO.Kpi.KpiResponse;
import com.bcs.management.DTO.Kpi.OcupacionEmpresaResponse;
import com.bcs.management.DTO.Kpi.OcupacionEmpresaResumenResponse;
import com.bcs.management.DTO.Soporte.SoporteResponse;
import com.bcs.management.DTO.Talento.TalentoResponse;
import com.bcs.management.DTO.Tribu.TribuResponse;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class KPIService {

    private static final double UMBRAL_DISPONIBLE = 50.0;
    private static final double UMBRAL_SOBRECARGADO = 85.0;
    private static final String EMPRESA_SIN_ASIGNAR = "Sin empresa";

    private final CelulaService celulaService;
    private final TalentoCelulaService talentoCelulaService;
    private final TribuService tribuService;
    private final TalentoService talentoService;
    private final IniciativaService iniciativaService;
    private final SoporteService soporteService;

    public KPIService(CelulaService celulaService,
                      TalentoCelulaService talentoCelulaService,
                      TribuService tribuService,
                      TalentoService talentoService,
                      IniciativaService iniciativaService,
                      SoporteService soporteService) {
        this.celulaService = celulaService;
        this.talentoCelulaService = talentoCelulaService;
        this.tribuService = tribuService;
        this.talentoService = talentoService;
        this.iniciativaService = iniciativaService;
        this.soporteService = soporteService;
    }

    @Transactional(readOnly = true)
    public List<KpiResponse> obtenerKpis() {
        log.debug("Calculando KPIs del dashboard");
        List<CelulaResponse> celulas = celulaService.getAllCelulas();
        List<CelulaConteoDTO> conteos = talentoCelulaService.obtenerConteo();
        List<TribuResponse> tribus = tribuService.getAllTribus();
        List<TalentoResponse> talentos = talentoService.getAllTalentos();
        List<IniciativaResponse> iniciativas = iniciativaService.getAllIniciativas();
        List<SoporteResponse> soportes = soporteService.getAllSoporte();

        LocalDate hoy = LocalDate.now();

        List<KpiResponse> kpis = List.of(
                kpiDotacion(celulas, conteos),
                kpiIniciativas(iniciativas, hoy),
                kpiTalento(talentos),
                kpiSoporte(soportes, talentos, hoy),
                kpiGobernanza(tribus, celulas),
                kpiCapacidad(iniciativas, celulas, talentos));

        log.debug("KPIs calculados: {} indicadores sobre {} células, {} tribus, "
                        + "{} talentos, {} iniciativas y {} soportes",
                kpis.size(), celulas.size(), tribus.size(), talentos.size(),
                iniciativas.size(), soportes.size());
        return kpis;
    }

    /**
     * Ocupación del talento agrupada por empresa. Todo el cálculo (promedios y
     * clasificación por rangos) ocurre aquí; el frontend solo dibuja el gráfico.
     */
    @Transactional(readOnly = true)
    public OcupacionEmpresaResumenResponse obtenerOcupacionPorEmpresa() {
        log.debug("Calculando ocupación de talento por empresa");
        OcupacionEmpresaResumenResponse resumen =
                construirResumenOcupacionPorEmpresa(talentoService.getAllTalentos());
        log.debug("Empresas con talentos: {}", resumen.empresas().size());
        return resumen;
    }

    /**
     * Agrupa por empresa (sin distinguir mayúsculas ni espacios sobrantes) y
     * resume la ocupación. Se expone a nivel de paquete para poder probarlo sin
     * levantar el contexto de Spring.
     */
    static OcupacionEmpresaResumenResponse construirResumenOcupacionPorEmpresa(
            List<TalentoResponse> talentos) {

        Map<String, List<TalentoResponse>> porEmpresa = talentos.stream()
                .collect(Collectors.groupingBy(
                        talento -> normalizarEmpresa(talento.empresa()),
                        () -> new TreeMap<>(String.CASE_INSENSITIVE_ORDER),
                        Collectors.toList()));

        List<OcupacionEmpresaResponse> empresas = porEmpresa.entrySet().stream()
                .map(entry -> resumirEmpresa(entry.getKey(), entry.getValue()))
                .toList();

        double promedioGeneral = talentos.isEmpty()
                ? 0.0
                : redondear(talentos.stream()
                        .mapToDouble(KPIService::ocupacionDe)
                        .average()
                        .orElse(0.0));

        return new OcupacionEmpresaResumenResponse(promedioGeneral, empresas);
    }

    private static OcupacionEmpresaResponse resumirEmpresa(String empresa,
                                                           List<TalentoResponse> talentos) {
        List<Double> ocupaciones = talentos.stream()
                .map(KPIService::ocupacionDe)
                .toList();

        double promedio = redondear(ocupaciones.stream()
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(0.0));

        long disponibles = ocupaciones.stream()
                .filter(ocupacion -> ocupacion < UMBRAL_DISPONIBLE)
                .count();
        long sobrecargados = ocupaciones.stream()
                .filter(ocupacion -> ocupacion > UMBRAL_SOBRECARGADO)
                .count();
        long optimos = ocupaciones.size() - disponibles - sobrecargados;

        return new OcupacionEmpresaResponse(
                empresa,
                ocupaciones.size(),
                promedio,
                disponibles,
                optimos,
                sobrecargados);
    }

    private static double ocupacionDe(TalentoResponse talento) {
        double ocupacion = talento.ocupacion() != null ? talento.ocupacion() : 0.0;
        return Math.max(0.0, Math.min(100.0, ocupacion));
    }

    private static String normalizarEmpresa(String empresa) {
        return empresa == null || empresa.isBlank() ? EMPRESA_SIN_ASIGNAR : empresa.trim();
    }

    private static double redondear(double valor) {
        return Math.round(valor * 10.0) / 10.0;
    }

    private KpiResponse kpiDotacion(List<CelulaResponse> celulas, List<CelulaConteoDTO> conteos) {
        Map<Long, Long> conteoMap = conteos.stream()
                .collect(Collectors.toMap(CelulaConteoDTO::idCelula, CelulaConteoDTO::totalTalentos,
                        (primero, segundo) -> segundo));

        long totalRequeridos = celulas.stream()
                .mapToLong(CelulaResponse::talento_requerido)
                .sum();
        long totalAsignados = celulas.stream()
                .mapToLong(celula -> conteoMap.getOrDefault(celula.id_celula(), 0L))
                .sum();
        long coberturaCelulas = totalRequeridos > 0
                ? Math.round((double) totalAsignados / totalRequeridos * 100)
                : 0;
        long deficitTotal = celulas.stream()
                .mapToLong(celula -> Math.max(0,
                        celula.talento_requerido() - conteoMap.getOrDefault(celula.id_celula(), 0L)))
                .sum();

        String tone = totalRequeridos == 0
                ? "neutral"
                : coberturaCelulas >= 90 ? "success" : coberturaCelulas >= 70 ? "warning" : "danger";

        return new KpiResponse(
                "dotacion-celulas",
                "Dotación de células",
                coberturaCelulas + "%",
                totalAsignados + " de " + totalRequeridos + " talentos requeridos",
                "diversity_3",
                tone,
                (int) coberturaCelulas,
                deficitTotal > 0 ? deficitTotal + " vacantes" : "Dotación completa",
                null,
                "Células activas",
                celulas.size() + " células",
                "/celulas");
    }

    private KpiResponse kpiIniciativas(List<IniciativaResponse> iniciativas, LocalDate hoy) {
        List<IniciativaResponse> activas = iniciativas.stream()
                .filter(iniciativa -> !esCompletada(iniciativa))
                .toList();
        long completadas = iniciativas.size() - activas.size();
        long vencidas = activas.stream()
                .filter(iniciativa -> iniciativa.fecha_fin() != null
                        && iniciativa.fecha_fin().isBefore(hoy))
                .count();
        long enRiesgo = activas.stream()
                .filter(iniciativa -> {
                    String key = normalizar(iniciativa.estado());
                    double avance = iniciativa.porcentaje_proyecto() != null
                            ? iniciativa.porcentaje_proyecto()
                            : 0.0;
                    boolean altoAvance = avance >= 0.85;
                    boolean vigente = iniciativa.fecha_fin() == null
                            || !iniciativa.fecha_fin().isBefore(hoy);
                    return (key.contains("riesgo") || altoAvance) && vigente;
                })
                .count();
        long avancePromedio = activas.isEmpty()
                ? 0
                : Math.round(activas.stream()
                        .mapToDouble(iniciativa -> iniciativa.porcentaje_proyecto() != null
                                ? iniciativa.porcentaje_proyecto()
                                : 0.0)
                        .average()
                        .orElse(0.0) * 100);

        String tone = vencidas > 0 ? "danger" : enRiesgo > 0 ? "warning" : "accent";
        String badge = vencidas > 0
                ? vencidas + " vencidas"
                : enRiesgo > 0 ? enRiesgo + " en riesgo" : "Al día";

        return new KpiResponse(
                "salud-iniciativas",
                "Salud de iniciativas",
                activas.size() + " activas",
                "Avance medio del portafolio: " + avancePromedio + "%",
                "flag",
                tone,
                (int) avancePromedio,
                badge,
                null,
                "Portafolio total",
                iniciativas.size() + " (" + completadas + " cerradas)",
                "/iniciativas");
    }

    private KpiResponse kpiTalento(List<TalentoResponse> talentos) {
        List<Double> ocupaciones = talentos.stream()
                .map(talento -> Math.max(0.0, talento.ocupacion() != null ? talento.ocupacion() : 0.0))
                .toList();
        long ocupacionPromedio = ocupaciones.isEmpty()
                ? 0
                : Math.round(ocupaciones.stream().mapToDouble(Double::doubleValue).average().orElse(0.0));
        long sobrecargados = ocupaciones.stream()
                .filter(ocupacion -> ocupacion > UMBRAL_SOBRECARGADO)
                .count();
        long disponibles = ocupaciones.stream()
                .filter(ocupacion -> ocupacion < UMBRAL_DISPONIBLE)
                .count();

        String tone = sobrecargados > 0 ? "danger" : ocupacionPromedio > 75 ? "warning" : "success";
        String badge = sobrecargados > 0 ? sobrecargados + " sobrecargados" : "Carga óptima";

        return new KpiResponse(
                "carga-talento",
                "Ocupación de talento",
                ocupacionPromedio + "%",
                "Carga real promedio en " + talentos.size() + " talentos",
                "badge",
                tone,
                (int) ocupacionPromedio,
                badge,
                null,
                "Capacidad disponible (<50%)",
                disponibles + " talentos",
                "/talentos");
    }

    private KpiResponse kpiSoporte(List<SoporteResponse> soportes,
                                   List<TalentoResponse> talentos,
                                   LocalDate hoy) {
        Map<Long, Double> ocupacionPorTalento = talentos.stream()
                .collect(Collectors.toMap(TalentoResponse::id,
                        talento -> talento.ocupacion() != null ? talento.ocupacion() : 0.0,
                        (primero, segundo) -> segundo));

        List<SoporteResponse> guardiasHoy = soportes.stream()
                .filter(soporte -> soporte.fecha_inicio() != null
                        && soporte.fecha_fin() != null
                        && !soporte.fecha_inicio().isAfter(hoy)
                        && !soporte.fecha_fin().isBefore(hoy))
                .toList();
        long proximosTurnos = soportes.stream()
                .filter(soporte -> soporte.fecha_inicio() != null
                        && soporte.fecha_inicio().isAfter(hoy))
                .count();
        long conflictosCarga = guardiasHoy.stream()
                .filter(soporte -> ocupacionPorTalento.getOrDefault(soporte.id_talento(), 0.0) > 75)
                .count();

        String tone = conflictosCarga > 0
                ? "danger"
                : guardiasHoy.isEmpty() ? "warning" : "success";
        String badge = conflictosCarga > 0
                ? conflictosCarga + " conflicto carga"
                : guardiasHoy.isEmpty() ? "Sin guardia hoy" : "Cubierto";

        return new KpiResponse(
                "soporte-activo",
                "Guardia activa hoy",
                guardiasHoy.size() + " en turno",
                proximosTurnos + " turnos próximos programados",
                "support_agent",
                tone,
                guardiasHoy.isEmpty() ? 0 : 100,
                badge,
                null,
                "Periodos registrados",
                soportes.size() + " turnos",
                "/soporte");
    }

    private KpiResponse kpiGobernanza(List<TribuResponse> tribus, List<CelulaResponse> celulas) {
        long tribusConLider = tribus.stream().filter(tribu -> tribu.id_lider() != null).count();
        long celulasConLider = celulas.stream().filter(celula -> celula.id_lider() != null).count();
        long totalEstructuras = tribus.size() + celulas.size();
        long estructurasConLider = tribusConLider + celulasConLider;
        long sinLider = totalEstructuras - estructurasConLider;
        long gobernanzaPorcentaje = totalEstructuras > 0
                ? Math.round((double) estructurasConLider / totalEstructuras * 100)
                : 0;

        String tone = totalEstructuras == 0
                ? "neutral"
                : sinLider == 0 ? "success" : gobernanzaPorcentaje >= 75 ? "accent" : "warning";
        String badge = sinLider > 0 ? sinLider + " sin líder" : "100% asignado";

        return new KpiResponse(
                "gobernanza-liderazgo",
                "Gobernanza y liderazgo",
                gobernanzaPorcentaje + "%",
                estructurasConLider + " de " + totalEstructuras + " unidades con líder",
                "groups",
                tone,
                (int) gobernanzaPorcentaje,
                badge,
                null,
                "Estructura organizacional",
                tribus.size() + " tribus · " + celulas.size() + " células",
                "/tribus");
    }

    private KpiResponse kpiCapacidad(List<IniciativaResponse> iniciativas,
                                     List<CelulaResponse> celulas,
                                     List<TalentoResponse> talentos) {
        List<IniciativaResponse> activas = iniciativas.stream()
                .filter(iniciativa -> !esCompletada(iniciativa))
                .toList();

        double totalPersonasIniciativas = activas.stream()
                .mapToDouble(IniciativaResponse::personas)
                .sum();
        double totalCapacidad = activas.stream()
                .mapToDouble(IniciativaResponse::capacidad)
                .sum();
        String ratioPorCelula = celulas.isEmpty()
                ? "0"
                : String.format(Locale.US, "%.1f", (double) activas.size() / celulas.size());
        long ratioPersonasPlantilla = talentos.isEmpty()
                ? 0
                : Math.min(100, Math.round(totalPersonasIniciativas / talentos.size() * 100));

        return new KpiResponse(
                "capacidad-proyectos",
                "Demanda en proyectos",
                formatearNumero(totalPersonasIniciativas) + " cupos",
                "Capacidad declarada: " + formatearNumero(totalCapacidad) + " hrs",
                "insights",
                "accent",
                (int) ratioPersonasPlantilla,
                ratioPorCelula + " inic. / célula",
                null,
                "Presión sobre plantilla",
                ratioPersonasPlantilla + "%",
                "/iniciativas");
    }

    private boolean esCompletada(IniciativaResponse iniciativa) {
        String key = normalizar(iniciativa.estado());
        return key.contains("complet") || key.contains("cerrad") || key.contains("finaliz");
    }

    private String normalizar(String valor) {
        return valor == null ? "" : valor.trim().toLowerCase();
    }

    private String formatearNumero(double valor) {
        return valor == Math.rint(valor)
                ? String.valueOf((long) valor)
                : String.valueOf(valor);
    }
}
