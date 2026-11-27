import {
  AfterViewInit,
  Component,
  ElementRef,
  OnDestroy,
  computed,
  input,
  signal,
  viewChild,
} from '@angular/core';
import { DecimalPipe } from '@angular/common';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { Color, LegendPosition, NgxChartsModule, ScaleType } from '@swimlane/ngx-charts';
import { OcupacionEmpresaItem } from '../../ocupacion-empresa.model';

export interface OcupacionEmpresaSerie {
  name: string;
  value: number;
}

export interface OcupacionEmpresaDatum {
  name: string;
  series: OcupacionEmpresaSerie[];
}

@Component({
  selector: 'app-ocupacion-empresa-chart',
  imports: [DecimalPipe, MatCardModule, MatIconModule, NgxChartsModule],
  templateUrl: './ocupacion-empresa-chart.html',
  styleUrl: './ocupacion-empresa-chart.css',
})
export class OcupacionEmpresaChart implements AfterViewInit, OnDestroy {
  readonly empresas = input<OcupacionEmpresaItem[]>([]);
  readonly promedioGeneral = input<number>(0);

  private readonly chartHost = viewChild<ElementRef<HTMLElement>>('chartHost');
  private observer?: ResizeObserver;

  readonly view = signal<[number, number]>([720, 400]);

  readonly showXAxis = true;
  readonly showYAxis = true;
  readonly showLegend = true;
  readonly showXAxisLabel = true;
  readonly showYAxisLabel = true;
  readonly xAxisLabel = 'Empresas';
  readonly yAxisLabel = 'Talentos';
  readonly legendTitle = '';
  readonly legendPosition = LegendPosition.Below;
  readonly gradient = false;
  readonly barPadding = 10;
  readonly rotateXAxisTicks = true;
  readonly maxXAxisTickLength = 18;
  readonly wrapTicks = true;

  readonly colorScheme: Color = {
    name: 'ocupacionEmpresa',
    selectable: true,
    group: ScaleType.Ordinal,
    domain: ['#059669', '#2563eb', '#9f1239'],
  };

  /**
   * Solo traduce los conteos que ya calculó el backend al formato de
   * ngx-charts. No hay cálculos de negocio en el frontend.
   */
  readonly data = computed<OcupacionEmpresaDatum[]>(() =>
    this.empresas().map((empresa) => ({
      name: empresa.empresa,
      series: [
        { name: 'Disponible (<50%)', value: empresa.disponibles },
        { name: 'Óptima (50-85%)', value: empresa.optimos },
        { name: 'Sobrecargada (>85%)', value: empresa.sobrecargados },
      ],
    })),
  );

  ngAfterViewInit(): void {
    const host = this.chartHost();
    if (!host || typeof ResizeObserver === 'undefined') {
      return;
    }

    this.observer = new ResizeObserver(([entry]) => {
      const width = Math.max(320, Math.floor(entry.contentRect.width));
      this.view.set([width, 400]);
    });
    this.observer.observe(host.nativeElement);
  }

  ngOnDestroy(): void {
    this.observer?.disconnect();
  }
}
