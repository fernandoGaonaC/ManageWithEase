import { Component, inject, OnInit, signal } from '@angular/core'; 
import { TribuApi } from './tribu-api';

@Component({
  imports: [],
  selector: 'app-tribus-feature',
  styleUrl: './tribus_feature.css',
  templateUrl: './tribus_feature.html',
})
export class Tribus_feature implements OnInit {
  private TribuApi = inject(TribuApi);
  
  tribus = signal<any[]>([]);

  ngOnInit(): void {
    this.TribuApi.getTribus().subscribe({
      next: (data) => {
        this.tribus.set(data);
        console.log(data);
      },
      error: (err) => {
        console.log("Ocurrió un error", err);
      }
    });
  }
}
