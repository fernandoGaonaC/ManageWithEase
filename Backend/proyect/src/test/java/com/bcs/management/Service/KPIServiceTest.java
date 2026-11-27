package com.bcs.management.Service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.bcs.management.DTO.Kpi.OcupacionEmpresaResumenResponse;
import com.bcs.management.DTO.Talento.TalentoResponse;

@ExtendWith(MockitoExtension.class)
class KPIServiceTest {

    @Mock
    private TalentoService talentoService;

    @InjectMocks
    private KPIService kpiService;

    @Test
    void obtenerOcupacionPorEmpresa_agrupaPorEmpresaYClasificaPorRangos() {
        when(talentoService.getAllTalentos()).thenReturn(List.of(
                talento("ACME", 30.0),
                talento("acme ", 60.0),
                talento("Globex", 90.0),
                talento("Globex", 50.0)));

        OcupacionEmpresaResumenResponse resumen = kpiService.obtenerOcupacionPorEmpresa();

        assertThat(resumen.empresas()).hasSize(2);

        var acme = resumen.empresas().get(0);
        assertThat(acme.empresa()).isEqualTo("ACME");
        assertThat(acme.totalTalentos()).isEqualTo(2);
        assertThat(acme.ocupacionPromedio()).isEqualTo(45.0);
        assertThat(acme.disponibles()).isEqualTo(1);
        assertThat(acme.optimos()).isEqualTo(1);
        assertThat(acme.sobrecargados()).isZero();

        var globex = resumen.empresas().get(1);
        assertThat(globex.empresa()).isEqualTo("Globex");
        assertThat(globex.totalTalentos()).isEqualTo(2);
        assertThat(globex.ocupacionPromedio()).isEqualTo(70.0);
        assertThat(globex.disponibles()).isZero();
        assertThat(globex.optimos()).isEqualTo(1);
        assertThat(globex.sobrecargados()).isEqualTo(1);

        assertThat(resumen.promedioGeneral()).isEqualTo(57.5);
    }

    @Test
    void obtenerOcupacionPorEmpresa_usaSinEmpresaYNormalizaLaOcupacion() {
        when(talentoService.getAllTalentos()).thenReturn(List.of(
                talento(null, null),
                talento("   ", 120.0)));

        OcupacionEmpresaResumenResponse resumen = kpiService.obtenerOcupacionPorEmpresa();

        assertThat(resumen.empresas()).hasSize(1);

        var sinEmpresa = resumen.empresas().get(0);
        assertThat(sinEmpresa.empresa()).isEqualTo("Sin empresa");
        assertThat(sinEmpresa.totalTalentos()).isEqualTo(2);
        assertThat(sinEmpresa.ocupacionPromedio()).isEqualTo(50.0);
        assertThat(sinEmpresa.disponibles()).isEqualTo(1);
        assertThat(sinEmpresa.optimos()).isZero();
        assertThat(sinEmpresa.sobrecargados()).isEqualTo(1);
        assertThat(resumen.promedioGeneral()).isEqualTo(50.0);
    }

    @Test
    void obtenerOcupacionPorEmpresa_devuelveResumenVacioSinTalentos() {
        when(talentoService.getAllTalentos()).thenReturn(List.of());

        OcupacionEmpresaResumenResponse resumen = kpiService.obtenerOcupacionPorEmpresa();

        assertThat(resumen.empresas()).isEmpty();
        assertThat(resumen.promedioGeneral()).isZero();
    }

    private static TalentoResponse talento(String empresa, Double ocupacion) {
        return new TalentoResponse(1L, "usuario", "Nombre Apellido", empresa, null,
                ocupacion, "Cargo", "Rol");
    }
}
