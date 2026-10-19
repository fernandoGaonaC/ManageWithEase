import { Component, effect, inject, input, signal } from '@angular/core';
import { MatIconModule } from '@angular/material/icon';
import { IniciativaApi } from '../iniciativa-api';
import { Iniciativa } from '../iniciativa.model';
import { IniciativaAvanceChart } from '../chart/iniciativa-avance-chart/iniciativa-avance-chart';

@Component({
  selector: 'app-iniciativa-avance',
  imports: [MatIconModule, IniciativaAvanceChart],
  templateUrl: './iniciativa-avance.html',
  styleUrl: './iniciativa-avance.css',
})
export class IniciativaAvance {
  private readonly api = inject(IniciativaApi);

  readonly idIniciativa = input.required<number>();

  readonly iniciativa = signal<Iniciativa | null>(null);
  readonly loading = signal(false);
  readonly error = signal<string | null>(null);

  constructor() {
    effect(() => {
      const id = this.idIniciativa();
      if (id) {
        this.load(id);
      }
    });
  }

  load(id: number): void {
    this.loading.set(true);
    this.error.set(null);
    this.api.getIniciativa(id).subscribe({
      next: (data) => {
        this.iniciativa.set(data);
        this.loading.set(false);
      },
      error: () => {
        this.error.set('No se pudo cargar el avance del proyecto.');
        this.loading.set(false);
      },
    });
  }
}
