import {
  AfterViewInit,
  Component,
  ElementRef,
  OnDestroy,
  input,
  signal,
  viewChild,
} from '@angular/core';
import { NgxChartsModule, Color, ScaleType } from '@swimlane/ngx-charts';
import { MatCardModule } from '@angular/material/card';
import { CelulaChartData } from '../../celula.model';

@Component({
  imports: [NgxChartsModule, MatCardModule],
  selector: 'app-celula-chart',
  styleUrl: './celula-chart.css',
  templateUrl: './celula-chart.html',
  standalone: true,
})
export class CelulaChart implements AfterViewInit, OnDestroy {
  datos = input<CelulaChartData[]>([], { alias: 'data' });

  private readonly chartHost = viewChild.required<ElementRef<HTMLElement>>('chartHost');
  private observer?: ResizeObserver;

  readonly view = signal<[number, number]>([640, 400]);

  readonly showXAxis = true;
  readonly showYAxis = true;
  readonly gradient = true;
  readonly showLegend = false;
  readonly showXAxisLabel = true;
  readonly xAxisLabel = 'Células';
  readonly showYAxisLabel = true;
  readonly yAxisLabel = 'Talentos';
  readonly barPadding = 12;
  readonly rotateXAxisTicks = true;
  readonly maxXAxisTickLength = 20;
  readonly wrapTicks = true;

  readonly colorScheme: Color = {
    name: 'celulasScheme',
    selectable: true,
    group: ScaleType.Ordinal,
    domain: ['#2563eb', '#059669', '#7c3aed', '#0f766e'],
  };

  ngAfterViewInit(): void {
    if (typeof ResizeObserver === 'undefined') {
      return;
    }

    this.observer = new ResizeObserver(([entry]) => {
      const width = Math.max(320, Math.floor(entry.contentRect.width));
      this.view.set([width, 400]);
    });
    this.observer.observe(this.chartHost().nativeElement);
  }

  ngOnDestroy(): void {
    this.observer?.disconnect();
  }

  onSelect(event: unknown): void {
    console.log('Elemento seleccionado:', event);
  }
}
