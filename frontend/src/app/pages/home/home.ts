import { Component } from '@angular/core';
import { Dashboard } from '../../features/dashboard/dashboard';
import { Seguimiento } from '../../features/seguimiento/seguimiento';



@Component({
  selector: 'app-home',
  imports: [Dashboard,Seguimiento],
  templateUrl: './home.html',
  styleUrl: './home.css',
})
export class Home {

}
