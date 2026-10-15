import { Component } from '@angular/core';
import { IniciativasFeature } from '../../features/iniciativas/iniciativas';

@Component({
  selector: 'app-iniciativas-page',
  imports: [IniciativasFeature],
  styleUrl: './iniciativas.css',
  templateUrl: './iniciativas.html',
})
export class Iniciativas {}
