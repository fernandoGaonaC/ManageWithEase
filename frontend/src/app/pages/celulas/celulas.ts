import { Component } from '@angular/core';
import { CelulasFeature } from '../../features/celulas/celulas';

@Component({
  selector: 'app-celulas-page',
  imports: [CelulasFeature],
  styleUrl: './celulas.css',
  templateUrl: './celulas.html',
})
export class Celulas {}
