import { Routes } from '@angular/router';
import { Iniciativas } from './pages/iniciativas/iniciativas';
import { Home } from './pages/home/home';
import { Talentos } from './pages/talentos/talentos';
import { Celulas } from './pages/celulas/celulas';
import { Tribus } from './pages/tribus/tribus';
import { Soporte } from './pages/soporte/soporte';
export const routes: Routes = [
    {path:"", redirectTo:"home", pathMatch:"full"},
    {path:"home", component:Home},
    {path:"iniciativas",component:Iniciativas},
    {path:"talentos",component:Talentos},
    {path:"celulas", component:Celulas},
    {path:"tribus",component:Tribus},
    {path:"soporte", component:Soporte}

];
