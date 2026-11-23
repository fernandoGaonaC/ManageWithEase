package com.bcs.management.Seeder;

import com.bcs.management.DTO.Celula.CelulaRequest;
import com.bcs.management.DTO.Detalle.DetalleRequest;
import com.bcs.management.DTO.Iniciativa.IniciativaRequest;
import com.bcs.management.DTO.Talento.TalentoRequest;
import com.bcs.management.DTO.TalentoCelula.TalentoCelulaRequest;
import com.bcs.management.DTO.Tribu.TribuRequest;
import com.bcs.management.Entity.Celula;
import com.bcs.management.Entity.DetalleIniciativa;
import com.bcs.management.Entity.Iniciativa;
import com.bcs.management.Entity.Talento;
import com.bcs.management.Entity.TalentoCelula;
import com.bcs.management.Entity.Tribu;
import com.bcs.management.Repository.CelulaRepository;
import com.bcs.management.Repository.DetalleRepository;
import com.bcs.management.Repository.IniciativaRepository;
import com.bcs.management.Repository.TalentoCelulaRepository;
import com.bcs.management.Repository.TalentoRepository;
import com.bcs.management.Repository.TribuRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.datafaker.Faker;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

@Slf4j
@Component
@Profile("dev")
@RequiredArgsConstructor
public class DatabaseSeeder implements CommandLineRunner {

    private final TalentoRepository talentoRepository;
    private final TribuRepository tribuRepository;
    private final CelulaRepository celulaRepository;
    private final TalentoCelulaRepository talentoCelulaRepository;
    private final IniciativaRepository iniciativaRepository;
    private final DetalleRepository detalleRepository;

    @Override
    @Transactional
    public void run(String... args) {
        if (talentoRepository.count() > 0 || tribuRepository.count() > 0) {
            log.info("La base de datos ya contiene registros. Omitiendo siembra.");
            return;
        }

        log.info("Iniciando siembra completa de la base de datos...");
        Faker faker = new Faker(Locale.of("es", "CO"));

        // =========================================================================
        // 1. GENERAR TALENTOS (20 talentos)
        // =========================================================================
        String[] cargos = {"Desarrollador Backend", "Desarrollador Frontend", "Arquitecto Cloud", "Analista QA", "Scrum Master", "Tech Lead"};
        String[] roles = {"ADMIN", "LIDER", "COLABORADOR"};
        List<Talento> talentos = new ArrayList<>();

        for (int i = 0; i < 20; i++) {
            TalentoRequest request = new TalentoRequest(
                faker.regexify("[A-Z0-9]{8}"),
                faker.name().fullName(),
                "BCS",
                faker.phoneNumber().cellPhone(),
                cargos[faker.random().nextInt(cargos.length)],
                i < 9 ? "LIDER" : roles[faker.random().nextInt(roles.length)]
            );

            Talento talento = request.toEntity();
            talento.setActivo(true);
            talentos.add(talentoRepository.saveAndFlush(talento));
        }

        // =========================================================================
        // 2. GENERAR TRIBUS (3 tribus)
        // =========================================================================
        String[] nombresTribus = {"Tribu Canales Digitales", "Tribu Core Financiero", "Tribu Datos e Inteligencia"};
        String[] codigosTribus = {"TRI-DIG", "TRI-COR", "TRI-DAT"};
        List<Tribu> tribus = new ArrayList<>();

        for (int i = 0; i < nombresTribus.length; i++) {
            Talento liderTribu = talentos.get(i);

            TribuRequest request = new TribuRequest(
                nombresTribus[i],
                liderTribu.getId(),
                codigosTribus[i]
            );

            Tribu tribu = request.toEntity();
            tribu.setLider(liderTribu);
            tribus.add(tribuRepository.saveAndFlush(tribu));
        }

        // =========================================================================
        // 3. GENERAR CÉLULAS (6 células, 2 por tribu)
        // =========================================================================
        String[] nombresCelulas = {
            "Célula App Móvil", "Célula Portal Web",
            "Célula Pagos y Transferencias", "Célula Créditos",
            "Célula Analítica Avanzada", "Célula Gobierno de Datos"
        };
        List<Celula> celulas = new ArrayList<>();

        for (int i = 0; i < nombresCelulas.length; i++) {
            Tribu tribuAsignada = tribus.get(i / 2);
            Talento liderCelula = talentos.get(3 + i);
            int requeridos = faker.number().numberBetween(4, 7);

            CelulaRequest request = new CelulaRequest(
                nombresCelulas[i],
                liderCelula.getId(),
                tribuAsignada.getId_tribu(),
                requeridos
            );

            Celula celula = request.toEntity();
            celula.setId_Lider(liderCelula);
            celula.setTribu(tribuAsignada);
            celulas.add(celulaRepository.saveAndFlush(celula));
        }

        // =========================================================================
        // 4. INCORPORAR TALENTOS EN LAS CÉLULAS (4 talentos por célula = 24)
        // =========================================================================
        String[] rolesCelula = {"Desarrollador Backend", "Desarrollador Frontend", "Analista QA", "Scrum Master", "DevOps"};
        int totalAsignacionesCelula = 0;

        for (Celula celula : celulas) {
            List<Talento> candidatos = new ArrayList<>(talentos);
            Collections.shuffle(candidatos);

            for (int j = 0; j < 4; j++) {
                Talento miembro = candidatos.get(j);
                String rolEnCelula = rolesCelula[faker.random().nextInt(rolesCelula.length)];

                TalentoCelulaRequest request = new TalentoCelulaRequest(
                    celula.getId_celula(),
                    miembro.getId(),
                    rolEnCelula
                );

                TalentoCelula relacion = request.toEntity();
                relacion.setCelula(celula);
                relacion.setTalento(miembro);
                talentoCelulaRepository.saveAndFlush(relacion);
                totalAsignacionesCelula++;
            }
        }

        // =========================================================================
        // 5. GENERAR INICIATIVAS (2 por célula = 12 iniciativas)
        // =========================================================================
        String[] estadosIniciativa = {"EN PROGRESO", "PLANEADA", "EN RIESGO", "FINALIZADA"};
        List<Iniciativa> iniciativas = new ArrayList<>();
        long planviewCounter = 100500L;

        for (Celula celula : celulas) {
            for (int k = 1; k <= 2; k++) {
                planviewCounter++;
                Talento responsable = celula.getId_Lider();
                LocalDate inicio = LocalDate.now().minusDays(faker.number().numberBetween(10, 60));
                LocalDate fin = inicio.plusDays(faker.number().numberBetween(45, 120));

                IniciativaRequest request = new IniciativaRequest(
                    planviewCounter,
                    "Iniciativa " + faker.commerce().productName(),
                    estadosIniciativa[faker.random().nextInt(estadosIniciativa.length)],
                    3.0,
                    100,
                    faker.lorem().sentence(10),
                    "Avance acorde al cronograma del sprint.",
                    inicio,
                    fin,
                    responsable.getId(),
                    celula.getId_celula()
                );

                Iniciativa iniciativa = request.toEntity();
                iniciativa.setTalento(responsable);
                iniciativa.setCelula(celula);
                iniciativas.add(iniciativaRepository.saveAndFlush(iniciativa));
            }
        }

        // =========================================================================
        // 6. GENERAR DETALLE DE INICIATIVA (3 talentos por iniciativa = 36)
        // =========================================================================
        double[] distribucionPorcentaje = {50.0, 30.0, 20.0};
        int totalDetalles = 0;

        for (Iniciativa iniciativa : iniciativas) {
            List<Talento> equipo = new ArrayList<>(talentos);
            Collections.shuffle(equipo);

            for (int m = 0; m < 3; m++) {
                Talento talentoAsignado = equipo.get(m);
                double porcentaje = distribucionPorcentaje[m];

                DetalleRequest request = new DetalleRequest(
                    iniciativa.getPlanview(),
                    talentoAsignado.getId(),
                    porcentaje
                );

                DetalleIniciativa detalle = request.toEntity();
                detalle.setIniciativa(iniciativa);
                detalle.setTalento(talentoAsignado);
                detalleRepository.saveAndFlush(detalle);
                totalDetalles++;
            }
        }

        log.info("Siembra finalizada: {} talentos, {} tribus, {} células, {} asignaciones, {} iniciativas y {} detalles.",
                talentos.size(), tribus.size(), celulas.size(), totalAsignacionesCelula, iniciativas.size(), totalDetalles);
    }
}
