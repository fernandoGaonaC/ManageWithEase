import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { forkJoin, of } from 'rxjs';
import { catchError } from 'rxjs/operators';
import { MatIconModule } from '@angular/material/icon';
import { KpiCard, KpiCardItem, KpiTone } from '../../shared/kpi-card/kpi-card';
import { CelulaApi } from '../celulas/celula-api';
import { Celula, ConteoCelula } from '../celulas/celula.model';
import { TribuApi } from '../tribus/tribu-api';
import { Tribu } from '../tribus/tribu.model';
import { TalentoApi } from '../talentos/talentos-api';
import { Talento } from '../talentos/talento.model';
import { IniciativaApi } from '../iniciativas/iniciativa-api';
import { Iniciativa } from '../iniciativas/iniciativa.model';
import { SoporteApi } from '../soporte/soporte-api';
import { Soporte } from '../soporte/soporte.model';

@Component({
  selector: 'app-dashboard',
  imports: [MatIconModule, KpiCard],
  styleUrl: './dashboard.css',
  templateUrl: './dashboard.html',
})
export class Dashboard implements OnInit {
  private readonly celulaApi = inject(CelulaApi);
  private readonly tribuApi = inject(TribuApi);
  private readonly talentoApi = inject(TalentoApi);
  private readonly iniciativaApi = inject(IniciativaApi);
  private readonly soporteApi = inject(SoporteApi);

  readonly celulas = signal<Celula[]>([]);
  readonly conteosCelula = signal<ConteoCelula[]>([]);
  readonly tribus = signal<Tribu[]>([]);
  readonly talentos = signal<Talento[]>([]);
  readonly iniciativas = signal<Iniciativa[]>([]);
  readonly soportes = signal<Soporte[]>([]);
  readonly loading = signal(false);
  readonly error = signal<string | null>(null);

  readonly kpis = computed<KpiCardItem[]>(() => {
    const celulas = this.celulas();
    const conteos = this.conteosCelula();
    const tribus = this.tribus();
    const talentos = this.talentos();
    const iniciativas = this.iniciativas();
    const soportes = this.soportes();

    // 1. KPI: Dotación de células
    const conteoMap = new Map(conteos.map((c) => [c.idCelula, c.totalTalentos]));
    const totalRequeridos = celulas.reduce((acc, c) => acc + (c.talento_requerido ?? 0), 0);
    const totalAsignados = celulas.reduce((acc, c) => acc + (conteoMap.get(c.id_celula) ?? 0), 0);
    const coberturaCelulas =
      totalRequeridos > 0 ? Math.round((totalAsignados / totalRequeridos) * 100) : 0;
    const deficitTotal = celulas.reduce((acc, c) => {
      const asignados = conteoMap.get(c.id_celula) ?? 0;
      return acc + Math.max(0, (c.talento_requerido ?? 0) - asignados);
    }, 0);
    const dotacionTone: KpiTone =
      totalRequeridos === 0
        ? 'neutral'
        : coberturaCelulas >= 90
          ? 'success'
          : coberturaCelulas >= 70
            ? 'warning'
            : 'danger';

    // 2. KPI: Portafolio y salud de iniciativas
    const hoy = new Date().toISOString().slice(0, 10);
    const esCompletada = (estado: string | null | undefined) => {
      const key = (estado ?? '').toLowerCase();
      return key.includes('complet') || key.includes('cerrad') || key.includes('finaliz');
    };
    const activas = iniciativas.filter((i) => !esCompletada(i.estado));
    const completadas = iniciativas.length - activas.length;
    const vencidas = activas.filter((i) => !!i.fecha_fin && i.fecha_fin < hoy).length;
    const enRiesgo = activas.filter((i) => {
      const key = (i.estado ?? '').toLowerCase();
      const altoAvance = (i.porcentaje_proyecto ?? 0) >= 0.85;
      return (key.includes('riesgo') || altoAvance) && (!i.fecha_fin || i.fecha_fin >= hoy);
    }).length;
    const avancePromedio =
      activas.length > 0
        ? Math.round(
            (activas.reduce((acc, i) => acc + (i.porcentaje_proyecto ?? 0), 0) / activas.length) *
              100,
          )
        : 0;
    const iniciativasTone: KpiTone = vencidas > 0 ? 'danger' : enRiesgo > 0 ? 'warning' : 'accent';

    // 3. KPI: Capacidad y carga de talento
    const ocupaciones = talentos.map((t) => Math.max(0, t.ocupacion ?? 0));
    const ocupacionPromedio =
      ocupaciones.length > 0
        ? Math.round(ocupaciones.reduce((a, b) => a + b, 0) / ocupaciones.length)
        : 0;
    const sobrecargados = ocupaciones.filter((o) => o > 85).length;
    const disponibles = ocupaciones.filter((o) => o < 50).length;
    const talentoTone: KpiTone =
      sobrecargados > 0 ? 'danger' : ocupacionPromedio > 75 ? 'warning' : 'success';

    // 4. KPI: Guardia y soporte activo hoy
    const ocupacionPorTalento = new Map(talentos.map((t) => [t.id, t.ocupacion ?? 0]));
    const guardiasHoy = soportes.filter(
      (s) =>
        s.fecha_inicio != null &&
        s.fecha_fin != null &&
        s.fecha_inicio <= hoy &&
        s.fecha_fin >= hoy,
    );
    const proximosTurnos = soportes.filter(
      (s) => s.fecha_inicio != null && s.fecha_inicio > hoy,
    ).length;
    const conflictosCarga = guardiasHoy.filter(
      (s) => (ocupacionPorTalento.get(s.id_talento) ?? 0) > 75,
    ).length;
    const soporteTone: KpiTone =
      conflictosCarga > 0 ? 'danger' : guardiasHoy.length === 0 ? 'warning' : 'success';

    // 5. KPI: Gobernanza de liderazgo (Tribus + Células con líder)
    const tribusConLider = tribus.filter((t) => t.id_lider != null).length;
    const celulasConLider = celulas.filter((c) => c.id_lider != null).length;
    const totalEstructuras = tribus.length + celulas.length;
    const estructurasConLider = tribusConLider + celulasConLider;
    const sinLider = totalEstructuras - estructurasConLider;
    const gobernanzaPorcentaje =
      totalEstructuras > 0 ? Math.round((estructurasConLider / totalEstructuras) * 100) : 0;
    const gobernanzaTone: KpiTone =
      totalEstructuras === 0
        ? 'neutral'
        : sinLider === 0
          ? 'success'
          : gobernanzaPorcentaje >= 75
            ? 'accent'
            : 'warning';

    // 6. KPI: Capacidad asignada en iniciativas activas
    const totalPersonasIniciativas = activas.reduce((acc, i) => acc + (i.personas ?? 0), 0);
    const totalCapacidad = activas.reduce((acc, i) => acc + (i.capacidad ?? 0), 0);
    const ratioPorCelula = celulas.length > 0 ? (activas.length / celulas.length).toFixed(1) : '0';
    const ratioPersonasPlantilla =
      talentos.length > 0
        ? Math.min(100, Math.round((totalPersonasIniciativas / talentos.length) * 100))
        : 0;

    return [
      {
        id: 'dotacion-celulas',
        label: 'Dotación de células',
        value: `${coberturaCelulas}%`,
        subtitle: `${totalAsignados} de ${totalRequeridos} talentos requeridos`,
        icon: 'diversity_3',
        tone: dotacionTone,
        progress: coberturaCelulas,
        badge: deficitTotal > 0 ? `${deficitTotal} vacantes` : 'Dotación completa',
        footerLabel: 'Células activas',
        footerValue: `${celulas.length} células`,
        link: '/celulas',
      },
      {
        id: 'salud-iniciativas',
        label: 'Salud de iniciativas',
        value: `${activas.length} activas`,
        subtitle: `Avance medio del portafolio: ${avancePromedio}%`,
        icon: 'flag',
        tone: iniciativasTone,
        progress: avancePromedio,
        badge:
          vencidas > 0 ? `${vencidas} vencidas` : enRiesgo > 0 ? `${enRiesgo} en riesgo` : 'Al día',
        footerLabel: 'Portafolio total',
        footerValue: `${iniciativas.length} (${completadas} cerradas)`,
        link: '/iniciativas',
      },
      {
        id: 'carga-talento',
        label: 'Ocupación de talento',
        value: `${ocupacionPromedio}%`,
        subtitle: `Carga real promedio en ${talentos.length} talentos`,
        icon: 'badge',
        tone: talentoTone,
        progress: ocupacionPromedio,
        badge: sobrecargados > 0 ? `${sobrecargados} sobrecargados` : 'Carga óptima',
        footerLabel: 'Capacidad disponible (<50%)',
        footerValue: `${disponibles} talentos`,
        link: '/talentos',
      },
      {
        id: 'soporte-activo',
        label: 'Guardia activa hoy',
        value: `${guardiasHoy.length} en turno`,
        subtitle: `${proximosTurnos} turnos próximos programados`,
        icon: 'support_agent',
        tone: soporteTone,
        progress: guardiasHoy.length > 0 ? 100 : 0,
        badge:
          conflictosCarga > 0
            ? `${conflictosCarga} conflicto carga`
            : guardiasHoy.length > 0
              ? 'Cubierto'
              : 'Sin guardia hoy',
        footerLabel: 'Periodos registrados',
        footerValue: `${soportes.length} turnos`,
        link: '/soporte',
      },
      {
        id: 'gobernanza-liderazgo',
        label: 'Gobernanza y liderazgo',
        value: `${gobernanzaPorcentaje}%`,
        subtitle: `${estructurasConLider} de ${totalEstructuras} unidades con líder`,
        icon: 'groups',
        tone: gobernanzaTone,
        progress: gobernanzaPorcentaje,
        badge: sinLider > 0 ? `${sinLider} sin líder` : '100% asignado',
        footerLabel: 'Estructura organizacional',
        footerValue: `${tribus.length} tribus · ${celulas.length} células`,
        link: '/tribus',
      },
      {
        id: 'capacidad-proyectos',
        label: 'Demanda en proyectos',
        value: `${totalPersonasIniciativas} cupos`,
        subtitle: `Capacidad declarada: ${totalCapacidad} hrs`,
        icon: 'insights',
        tone: 'accent',
        progress: ratioPersonasPlantilla,
        badge: `${ratioPorCelula} inic. / célula`,
        footerLabel: 'Presión sobre plantilla',
        footerValue: `${ratioPersonasPlantilla}%`,
        link: '/iniciativas',
      },
    ];
  });

  ngOnInit(): void {
    this.loadDashboard();
  }

  loadDashboard(): void {
    this.loading.set(true);
    this.error.set(null);

    forkJoin({
      celulas: this.celulaApi.getCelulas().pipe(catchError(() => of([] as Celula[]))),
      conteos: this.celulaApi.getConteo().pipe(catchError(() => of([] as ConteoCelula[]))),
      tribus: this.tribuApi.getTribus().pipe(catchError(() => of([] as Tribu[]))),
      talentos: this.talentoApi.getTalentos().pipe(catchError(() => of([] as Talento[]))),
      iniciativas: this.iniciativaApi
        .getIniciativas()
        .pipe(catchError(() => of([] as Iniciativa[]))),
      soportes: this.soporteApi.getSoportes().pipe(catchError(() => of([] as Soporte[]))),
    }).subscribe({
      next: (res) => {
        this.celulas.set(res.celulas);
        this.conteosCelula.set(res.conteos);
        this.tribus.set(res.tribus);
        this.talentos.set(res.talentos);
        this.iniciativas.set(res.iniciativas);
        this.soportes.set(res.soportes);
        this.loading.set(false);
      },
      error: () => {
        this.error.set('No se pudieron cargar los indicadores administrativos.');
        this.loading.set(false);
      },
    });
  }
}
