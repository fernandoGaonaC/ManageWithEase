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
import { NgxChartsModule, Color, ScaleType, LegendPosition } from '@swimlane/ngx-charts';
import { MatCardModule } from '@angular/material/card';
import { Iniciativa } from '../../iniciativa.model';

@Component({
  selector: 'app-iniciativa-chart',
  standalone: true,
  imports: [NgxChartsModule, MatCardModule],
  styleUrl: './iniciativa-chart.css',
  templateUrl: './iniciativa-chart.html',
})
export class IniciativaChart implements AfterViewInit, OnDestroy {
  iniciativas = input<Iniciativa[]>([]);

  private readonly chartHost = viewChild.required<ElementRef<HTMLElement>>('chartHost');
  private observer?: ResizeObserver;

  readonly view = signal<[number, number]>([560, 440]);

  chartData = computed(() => {
    const conteoEstados: { [key: string]: number } = {};

    this.iniciativas().forEach((iniciativa) => {
      const estado = iniciativa.estado || 'Sin Estado';
      conteoEstados[estado] = (conteoEstados[estado] || 0) + 1;
    });

    return Object.keys(conteoEstados).map((estado) => ({
      name: estado,
      value: conteoEstados[estado],
    }));
  });

  readonly gradient = true;
  readonly showLegend = false;
  readonly showLabels = true;
  readonly isDoughnut = false;
  readonly legendPosition: LegendPosition = LegendPosition.Right;
  readonly maxLabelLength = 24;
  readonly trimLabels = true;

  readonly colorScheme: Color = {
    name: 'estadosTheme',
    selectable: true,
    group: ScaleType.Ordinal,
    domain: ['#005596', '#059669', '#0079c1', '#0f766e', '#475569'],
  };

  ngAfterViewInit(): void {
    if (typeof ResizeObserver === 'undefined') {
      return;
    }

    this.observer = new ResizeObserver(([entry]) => {
      const width = Math.max(320, Math.floor(entry.contentRect.width));
      this.view.set([width, 440]);
    });
    this.observer.observe(this.chartHost().nativeElement);
  }

  ngOnDestroy(): void {
    this.observer?.disconnect();
  }
}
