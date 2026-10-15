import { Component } from '@angular/core';
import { SoporteFeature } from '../../features/soporte/soporte';

@Component({
  selector: 'app-soporte-page',
  imports: [SoporteFeature],
  styleUrl: './soporte.css',
  templateUrl: './soporte.html',
})
export class Soporte {}
