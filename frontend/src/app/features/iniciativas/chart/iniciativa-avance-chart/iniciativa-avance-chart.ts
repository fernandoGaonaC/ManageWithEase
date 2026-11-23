import { Component, computed, effect, inject, input, signal } from '@angular/core';
import { NgxChartsModule, Color, ScaleType } from '@swimlane/ngx-charts';
import { MatCardModule } from '@angular/material/card';
import { DatePipe } from '@angular/common';
import { Iniciativa } from '../../iniciativa.model';
import { CelulaApi } from '../../../celulas/celula-api';
import { TalentoApi } from '../../../talentos/talentos-api';
import { estadoBadgeClass } from '../../../../shared/estado-badge';

@Component({
  selector: 'app-iniciativa-avance-chart',
  imports: [NgxChartsModule, MatCardModule, DatePipe],
  styleUrl: './iniciativa-avance-chart.css',
  templateUrl: './iniciativa-avance-chart.html',
})
export class IniciativaAvanceChart {
  private readonly celulaApi = inject(CelulaApi);
  private readonly talentoApi = inject(TalentoApi);

  readonly iniciativa = input.required<Iniciativa>();

  readonly view: [number, number] = [220, 220];

  readonly celulaNombre = signal('—');
  readonly liderNombre = signal('—');

  readonly estadoBadgeClass = estadoBadgeClass;

  readonly porcentajeAvance = computed(() => {
    const raw = this.iniciativa().porcentaje_proyecto ?? 0;
    const normalizado = Math.max(0, Math.min(1, raw));
    return Math.round(normalizado * 10000) / 100;
  });

  readonly data = computed(() => [{ name: 'Avance', value: this.porcentajeAvance() }]);

  readonly colorScheme = computed<Color>(() => {
    const pct = this.porcentajeAvance();
    let hexColor = '#2563eb';

    if (pct >= 100) {
      hexColor = '#10b981';
    } else if (pct < 25) {
      hexColor = '#f59e0b';
    }

    return {
      name: 'avanceDynamicTheme',
      selectable: false,
      group: ScaleType.Ordinal,
      domain: [hexColor],
    };
  });

  constructor() {
    effect(() => {
      const iniciativa = this.iniciativa();
      this.cargarCelula(iniciativa.id_celula);
      this.cargarLider(iniciativa.id_talento);
    });
  }

  private cargarCelula(idCelula: number): void {
    this.celulaApi.getCelula(idCelula).subscribe({
      next: (celula) => this.celulaNombre.set(celula.nombre),
      error: () => this.celulaNombre.set(`Célula #${idCelula}`),
    });
  }

  private cargarLider(idTalento: number): void {
    this.talentoApi.getTalento(idTalento).subscribe({
      next: (talento) => this.liderNombre.set(talento.nombre),
      error: () => this.liderNombre.set(`Talento #${idTalento}`),
    });
  }
}
