import { Routes } from '@angular/router';
import { Iniciativas } from './pages/iniciativas/iniciativas';
import { IniciativaDetallePage } from './pages/iniciativa-detalle/iniciativa-detalle';
import { Home } from './pages/home/home';
import { Talentos } from './pages/talentos/talentos';
import { TalentoInfo } from './pages/talentos/talento-info/talento-info/talento-info';
import { Celulas } from './pages/celulas/celulas';
import { Tribus } from './pages/tribus/tribus';
import { Soporte } from './pages/soporte/soporte';
import { CelulaDetallePage } from './pages/celula-detalle/celula-detalle';
import { ConfiguracionPage } from './pages/configuracion/configuracion';
export const routes: Routes = [
  { path: '', redirectTo: 'home', pathMatch: 'full' },
  { path: 'home', component: Home },
  { path: 'iniciativas', component: Iniciativas },
  { path: 'iniciativas/:id', component: IniciativaDetallePage },
  { path: 'talentos', component: Talentos },
  { path: 'celulas', component: Celulas },
  { path: 'tribus', component: Tribus },
  { path: 'soporte', component: Soporte },
  { path: 'configuracion', component: ConfiguracionPage },
  { path: 'talento/:id', component: TalentoInfo },
  { path: 'celula/:id', component: CelulaDetallePage },
];
