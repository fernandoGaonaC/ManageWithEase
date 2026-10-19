import { Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { ActivatedRoute } from '@angular/router';
import { map } from 'rxjs';
import { DetalleInfo } from '../../features/iniciativas/detalle-info/detalle-info';
import { IniciativaAvance } from '../../features/iniciativas/avance/iniciativa-avance';

@Component({
  selector: 'app-iniciativa-detalle-page',
  imports: [DetalleInfo, IniciativaAvance],
  templateUrl: './iniciativa-detalle.html',
})
export class IniciativaDetallePage {
  private readonly route = inject(ActivatedRoute);

  readonly id = toSignal(this.route.paramMap.pipe(map((params) => Number(params.get('id')))), {
    initialValue: 0,
  });
}
