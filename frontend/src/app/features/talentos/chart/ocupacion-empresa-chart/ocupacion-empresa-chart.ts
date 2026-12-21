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
import { OcupacionEmpresaItem } from '../../../dashboard/ocupacion-empresa.model';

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

  readonly view = signal<[number, number]>([520, 360]);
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
  readonly barPadding = 8;
  readonly rotateXAxisTicks = false;
  readonly maxXAxisTickLength = 16;
  readonly wrapTicks = true;

  formatearEjeY(valor: number): string {
    // Si el número es entero (no tiene decimales), lo muestra; si es .5, lo oculta
    return valor % 1 === 0 ? valor.toString() : '';
  }
  readonly colorScheme: Color = {
    name: 'ocupacionEmpresa',
    selectable: true,
    group: ScaleType.Ordinal,
    domain: ['#059669', '#005596', '#e30613'],
  };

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
      const availableWidth = entry.contentRect.width - 32;
      const width = Math.max(240, Math.floor(availableWidth));
      this.view.set([width, 460]);
    });

    this.observer.observe(host.nativeElement);
  }

  ngOnDestroy(): void {
    this.observer?.disconnect();
  }
}
