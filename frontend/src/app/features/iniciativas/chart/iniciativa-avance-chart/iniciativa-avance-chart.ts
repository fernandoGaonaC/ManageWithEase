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
import { NgxChartsModule, Color, ScaleType } from '@swimlane/ngx-charts';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';

@Component({
  selector: 'app-iniciativa-avance-chart',
  imports: [NgxChartsModule, MatCardModule, MatIconModule],
  styleUrl: './iniciativa-avance-chart.css',
  templateUrl: './iniciativa-avance-chart.html',
})
export class IniciativaAvanceChart implements AfterViewInit, OnDestroy {
  /** Avance del proyecto en escala 0..1. */
  avance = input<number>(0);
  subtitulo = input<string>('');

  private readonly chartHost = viewChild.required<ElementRef<HTMLElement>>('chartHost');
  private observer?: ResizeObserver;

  readonly view = signal<[number, number]>([480, 360]);

  readonly label = 'Total';
  readonly gradient = false;

  readonly data = computed(() => {
    const avance = Math.max(0, Math.min(1, this.avance() ?? 0));
    const porcentaje = Math.round(avance * 10000) / 100;

    return [
      { name: 'Avance', value: porcentaje },
      { name: 'Pendiente', value: Math.round((100 - porcentaje) * 100) / 100 },
    ];
  });

  readonly colorScheme: Color = {
    name: 'avanceTheme',
    selectable: false,
    group: ScaleType.Ordinal,
    // Acento para el avance y un gris tenue (similar al fondo) para el complemento.
    domain: ['#2563eb', '#e2e8f0'],
  };

  readonly valueFormatting = (value: number): string => `${value}%`;
  readonly percentageFormatting = (value: number): string => `${value}%`;

  ngAfterViewInit(): void {
    if (typeof ResizeObserver === 'undefined') {
      return;
    }

    this.observer = new ResizeObserver(([entry]) => {
      const width = Math.max(360, Math.floor(entry.contentRect.width));
      this.view.set([width, 360]);
    });
    this.observer.observe(this.chartHost().nativeElement);
  }

  ngOnDestroy(): void {
    this.observer?.disconnect();
  }
}
