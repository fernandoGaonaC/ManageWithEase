import { Component } from '@angular/core';
import { TribusFeature } from '../../features/tribus/tribus_feature';

@Component({
  selector: 'app-tribus',
  imports: [TribusFeature],
  styleUrl: './tribus.css',
  templateUrl: './tribus.html',
})
export class Tribus {}
