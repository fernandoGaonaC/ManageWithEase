import { Component, HostListener, signal } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';

interface NavItem {
  label: string;
  path: string;
  icon: string;
  exact?: boolean;
}

@Component({
  selector: 'app-sidebar',
  imports: [RouterLink, RouterLinkActive, RouterOutlet, MatIconModule],
  templateUrl: './sidebar.html',
  styleUrl: './sidebar.css',
})
export class Sidebar {
  readonly menuOpen = signal(false);

  readonly items: NavItem[] = [
    { label: 'Inicio', path: '/home', icon: 'dashboard', exact: true },
    { label: 'Iniciativas', path: '/iniciativas', icon: 'flag' },
    { label: 'Talentos', path: '/talentos', icon: 'badge' },
    { label: 'Células', path: '/celulas', icon: 'diversity_3' },
    { label: 'Tribus', path: '/tribus', icon: 'groups' },
    { label: 'Soporte', path: '/soporte', icon: 'support_agent' },
    { label: 'Configuración', path: '/configuracion', icon: 'settings' },
  ];

  toggleMenu(): void {
    this.menuOpen.update((open) => !open);
  }

  closeMenu(): void {
    this.menuOpen.set(false);
  }

  @HostListener('document:keydown.escape')
  onEscape(): void {
    this.closeMenu();
  }
}
