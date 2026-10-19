import { DecimalPipe } from '@angular/common';
import { Component, computed, effect, inject, input, signal } from '@angular/core';
import { MatIconModule } from '@angular/material/icon';
import { Router } from '@angular/router';
import { catchError, forkJoin, of } from 'rxjs';
import { DetalleApi } from '../../iniciativas/detalle-info/detalle-api';
import { Detalle } from '../../iniciativas/detalle-info/detalle.model';
import { IniciativaApi } from '../../iniciativas/iniciativa-api';
import { Iniciativa } from '../../iniciativas/iniciativa.model';
import { Talento } from '../talento.model';
import { TalentoApi } from '../talentos-api';
import { TalentoChart, TalentoChartDatum } from '../chart/talento-chart/talento-chart';

@Component({
  selector: 'app-talento-info-feature',
  imports: [DecimalPipe, MatIconModule, TalentoChart],
  templateUrl: './talento-info.html',
  styleUrl: './talento-info.css',
})
export class TalentoInfoFeature {
  private readonly talentoApi = inject(TalentoApi);
  private readonly detalleApi = inject(DetalleApi);
  private readonly iniciativaApi = inject(IniciativaApi);
  private readonly router = inject(Router);

  readonly usuario = input.required<string>();

  readonly talento = signal<Talento | null>(null);
  readonly detalles = signal<Detalle[]>([]);
  readonly iniciativas = signal<Iniciativa[]>([]);
  readonly loading = signal(false);
  readonly error = signal<string | null>(null);

  private readonly nombresPorIniciativa = computed(() => {
    const map = new Map<number, string>();
    this.iniciativas().forEach((iniciativa) => map.set(iniciativa.id_planview, iniciativa.nombre));
    return map;
  });

  readonly chartData = computed<TalentoChartDatum[]>(() => {
    const acumulado = new Map<number, number>();
    this.detalles().forEach((detalle) => {
      if (detalle.porcentaje_participacion <= 0) {
        return;
      }
      acumulado.set(
        detalle.id_planview,
        (acumulado.get(detalle.id_planview) ?? 0) + detalle.porcentaje_participacion,
      );
    });

    return Array.from(acumulado, ([idPlanview, value]) => ({
      name: this.nombresPorIniciativa().get(idPlanview) ?? `Iniciativa #${idPlanview}`,
      value,
    }));
  });

  readonly iniciativasAsignadas = computed(
    () => new Set(this.detalles().map((detalle) => detalle.id_planview)).size,
  );

  readonly totalParticipacion = computed(() =>
    this.detalles().reduce((total, detalle) => total + detalle.porcentaje_participacion, 0),
  );

  readonly totalCarga = computed(() =>
    this.detalles().reduce((total, detalle) => total + detalle.carga_real, 0),
  );

  constructor() {
    effect(() => {
      const usuario = this.usuario();
      if (usuario) {
        this.load(usuario);
      }
    });
  }

  load(usuario: string = this.usuario()): void {
    this.loading.set(true);
    this.error.set(null);

    forkJoin({
      talento: this.talentoApi.getTalento(usuario),
      detalles: this.detalleApi.getDetallesPorTalento(usuario),
      iniciativas: this.iniciativaApi.getIniciativas().pipe(catchError(() => of([]))),
    }).subscribe({
      next: ({ talento, detalles, iniciativas }) => {
        this.talento.set(talento);
        this.detalles.set(detalles);
        this.iniciativas.set(iniciativas);
        this.loading.set(false);
      },
      error: () => {
        this.error.set(
          'No se pudo cargar la información del talento. Verifica que el backend esté activo.',
        );
        this.loading.set(false);
      },
    });
  }

  back(): void {
    this.router.navigate(['/talentos']);
  }
}
