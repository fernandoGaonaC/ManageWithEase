import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';

interface Modulo {
  label: string;
  path: string;
  icon: string;
  desc: string;
}

@Component({
  selector: 'app-home',
  imports: [RouterLink, MatIconModule],
  templateUrl: './home.html',
  styleUrl: './home.css',
})
export class Home {
  readonly modulos: Modulo[] = [
    {
      label: 'Iniciativas',
      path: '/iniciativas',
      icon: 'flag',
      desc: 'Planifica y haz seguimiento a las iniciativas operativas.',
    },
    {
      label: 'Talentos',
      path: '/talentos',
      icon: 'badge',
      desc: 'Administra el personal operativo y sus datos de contacto.',
    },
    {
      label: 'Células',
      path: '/celulas',
      icon: 'diversity_3',
      desc: 'Organiza los equipos dentro de cada tribu.',
    },
    {
      label: 'Tribus',
      path: '/tribus',
      icon: 'groups',
      desc: 'Agrupa las células que conforman la compañía.',
    },
    {
      label: 'Soporte',
      path: '/soporte',
      icon: 'support_agent',
      desc: 'Registra los períodos de soporte por talento.',
    },
  ];
}
