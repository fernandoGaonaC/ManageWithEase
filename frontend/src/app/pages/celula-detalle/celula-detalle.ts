import { Component, OnInit, computed, effect, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { ActivatedRoute } from '@angular/router';
import { map } from 'rxjs';
import { CelulaDetalle } from '../../features/celulas/detalle/celula-detalle/celula-detalle';
import { CelulaApi } from '../../features/celulas/celula-api';
import { Celula } from '../../features/celulas/celula.model';
import { TribuApi } from '../../features/tribus/tribu-api';
import { Tribu } from '../../features/tribus/tribu.model';

@Component({
  selector: 'app-celula-detalle-page',
  imports: [CelulaDetalle],
  templateUrl: './celula-detalle.html',
})
export class CelulaDetallePage implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly api = inject(CelulaApi);
  private readonly tribuApi = inject(TribuApi);

  readonly id = toSignal(this.route.paramMap.pipe(map((params) => Number(params.get('id')))), {
    initialValue: 0,
  });

  readonly celula = signal<Celula | null>(null);
  readonly tribus = signal<Tribu[]>([]);

  readonly tribuNombre = computed(() => {
    const idTribu = this.celula()?.id_tribu;
    return (
      this.tribus().find((tribu) => tribu.id_tribu === idTribu)?.nombre ?? 'Sin tribu asignada'
    );
  });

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

  ngOnInit(): void {
    this.tribuApi.getTribus().subscribe({
      next: (data) => this.tribus.set(data),
    });
  }
}