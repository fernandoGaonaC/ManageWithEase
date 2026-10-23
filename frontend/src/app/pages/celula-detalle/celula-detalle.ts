import { Component, effect, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { ActivatedRoute } from '@angular/router';
import { map } from 'rxjs';
import { CelulaDetalle } from '../../features/celulas/detalle/celula-detalle/celula-detalle';
import { CelulaApi } from '../../features/celulas/celula-api';
import { Celula } from '../../features/celulas/celula.model';

@Component({
  selector: 'app-celula-detalle-page',
  imports: [CelulaDetalle],
  templateUrl: './celula-detalle.html',
})
export class CelulaDetallePage {
  private readonly route = inject(ActivatedRoute);
  private readonly api = inject(CelulaApi);

  readonly id = toSignal(this.route.paramMap.pipe(map((params) => Number(params.get('id')))), {
    initialValue: 0,
  });

  readonly celula = signal<Celula | null>(null);

  constructor() {
    effect(() => {
      const id = this.id();
      if (id) {
        this.api.getCelula(id).subscribe({
          next: (data) => this.celula.set(data),
        });
      }
    });
  }
}