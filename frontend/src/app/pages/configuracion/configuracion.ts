import { Component } from '@angular/core';
import { ConfiguracionFeature } from '../../features/configuracion/configuracion';

@Component({
  selector: 'app-configuracion',
  imports: [ConfiguracionFeature],
  template: '<app-configuracion-feature></app-configuracion-feature>',
})
export class ConfiguracionPage {}
