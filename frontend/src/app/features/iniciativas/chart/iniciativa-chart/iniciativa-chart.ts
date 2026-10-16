import { Component, input, computed } from '@angular/core';
import { NgxChartsModule, Color, ScaleType, LegendPosition } from '@swimlane/ngx-charts';
import { Iniciativa } from '../../iniciativa.model';

@Component({
  selector: 'app-iniciativa-chart',
  standalone: true,
  imports: [NgxChartsModule],
  styleUrl: './iniciativa-chart.css',
  templateUrl: './iniciativa-chart.html',
})
export class IniciativaChart {
  
  iniciativas = input<Iniciativa[]>([]);

  
  chartData = computed(() => {
    const conteoEstados: { [key: string]: number } = {};

    
    this.iniciativas().forEach(iniciativa => {
      const estado = iniciativa.estado || 'Sin Estado';
      conteoEstados[estado] = (conteoEstados[estado] || 0) + 1;
    });

    
    return Object.keys(conteoEstados).map(estado => ({
      name: estado,
      value: conteoEstados[estado]
    }));
  });

  view: [number, number]=[500,500] ;
  gradient: boolean = true;
  showLegend: boolean = true;
  showLabels: boolean =false;
  isDoughnut: boolean = false; 
  legendPosition: LegendPosition = LegendPosition.Right; // Posición de la leyenda abajo
   
  colorScheme: Color = {
    name: 'estadosTheme',
    selectable: true,
    group: ScaleType.Ordinal,
    domain: ['#00F5D4', '#7B2CBF','#20BF55', '#3A86FF'], 
  };
}
