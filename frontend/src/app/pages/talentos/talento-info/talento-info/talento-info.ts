import { Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { ActivatedRoute } from '@angular/router';
import { map } from 'rxjs';
import { TalentoInfoFeature } from '../../../../features/talentos/talento-info/talento-info';

@Component({
  selector: 'app-talento-info',
  imports: [TalentoInfoFeature],
  styleUrl: './talento-info.css',
  templateUrl: './talento-info.html',
})
export class TalentoInfo {
  private readonly route = inject(ActivatedRoute);

  readonly usuario = toSignal(
    this.route.paramMap.pipe(map((params) => params.get('usuario') ?? '')),
    { initialValue: '' },
  );
}
