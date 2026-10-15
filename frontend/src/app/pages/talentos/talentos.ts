import { Component } from '@angular/core';
import { TalentosFeature } from '../../features/talentos/talentos';

@Component({
  selector: 'app-talentos-page',
  imports: [TalentosFeature],
  styleUrl: './talentos.css',
  templateUrl: './talentos.html',
})
export class Talentos {}
