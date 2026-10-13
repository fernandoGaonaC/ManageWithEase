import { Component, signal } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import {Sidebar} from '../app/layout/sidebar/sidebar'
import { Tribus } from './features/tribus/tribus';
@Component({
  imports: [Sidebar,Tribus],
  selector: 'app-root',
  styleUrl: './app.css',
  templateUrl: './app.html',
})
export class App {
  protected readonly title = signal('ManageWithEase');
}
