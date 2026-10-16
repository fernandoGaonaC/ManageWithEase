import { Component, input } from '@angular/core';
import { NgxChartsModule, Color, ScaleType } from "@swimlane/ngx-charts";
import { ConteoCelula } from '../../celula.model';
import { MatCardModule } from '@angular/material/card';
@Component({
  imports: [NgxChartsModule,MatCardModule],
  selector: 'app-celula-chart',
  styleUrl: './celula-chart.css',
  templateUrl: './celula-chart.html',
  standalone:true,
})
export class CelulaChart {
  datos = input<ConteoCelula[]>([],{alias: 'data'});
  view: [number, number] = [400,400];

  showXAxis = true;
  showYAxis = true;
  gradient = true;
  showLegend = true;
  showXAxisLabel = true;
  xAxisLabel = 'Celulas';
  showYAxisLabel = true;
  yAxisLabel = 'Talentos';

  colorScheme: Color = {
    name: 'celulasScheme',
    selectable: true,
    group: ScaleType.Ordinal,
    domain: ['#00F5D4', '#7B2CBF', '#20BF55', '#3A86FF']
  };

  onSelect(event: any): void {
    console.log('Elemento seleccionado:', event);
  }
}
