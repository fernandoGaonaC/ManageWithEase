import { Component, inject, OnInit } from '@angular/core';
import { TribuApi } from './tribu-api';

@Component({
  imports: [],
  selector: 'app-tribus',
  styleUrl: './tribus.css',
  templateUrl: './tribus.html',
})

export class Tribus implements OnInit{
  private TribuApi=inject(TribuApi);
  tribus:any[]=[];
  ngOnInit(): void {
    this.TribuApi.getTribus().subscribe({
      next:(data)=>{
        this.tribus=data;
        console.log(this.tribus)
      },
      error:(err)=>{
        console.log("Ocurrio un error")
      }
    })
  }
}
