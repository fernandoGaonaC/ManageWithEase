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
import { MatIconModule } from '@angular/material/icon';

export interface TalentoChartDatum {
  name: string;
  value: number;
}

@Component({
  selector: 'app-talento-chart',
  imports: [NgxChartsModule, MatCardModule, MatIconModule],
  styleUrl: './talento-chart.css',
  templateUrl: './talento-chart.html',
})
export class TalentoChart implements AfterViewInit, OnDestroy {
  data = input<TalentoChartDatum[]>([]);

  private readonly chartHost = viewChild.required<ElementRef<HTMLElement>>('chartHost');
  private observer?: ResizeObserver;

  readonly view = signal<[number, number]>([640, 400]);

  readonly label = 'Total participación';
  readonly gradient = true;

  readonly colorScheme: Color = {
    name: 'talentoTheme',
    selectable: true,
    group: ScaleType.Ordinal,
    domain: ['#2563eb', '#0acc8e', '#7c3aed', '#0f766e', '#d97706', '#9f1239'],
  };

  readonly valueFormatting = (value: number): string => `${value}%`;
  readonly percentageFormatting = (value: number): string => `${value}%`;
  readonly nameFormatting = (name: string): string =>
    name.length > 26 ? `${name.slice(0, 24)}…` : name;

  ngAfterViewInit(): void {
    if (typeof ResizeObserver === 'undefined') {
      return;
    }

    this.observer = new ResizeObserver(([entry]) => {
      const width = Math.max(360, Math.floor(entry.contentRect.width));
      this.view.set([width, 400]);
    });
    this.observer.observe(this.chartHost().nativeElement);
  }

  ngOnDestroy(): void {
    this.observer?.disconnect();
  }
}
