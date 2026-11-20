import { Component, OnInit, signal, inject } from '@angular/core';
import { MatTableModule } from '@angular/material/table';
import { MatIconModule } from '@angular/material/icon';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { SeguimientoApi } from './api';

@Component({
  imports: [MatTableModule, MatIconModule, MatPaginatorModule],
  selector: 'app-seguimiento',
  styleUrl: './seguimiento.css',
  templateUrl: './seguimiento.html',
})
export class Seguimiento implements OnInit {
  private readonly api = inject(SeguimientoApi);
  readonly seguimientos = signal<any[]>([]);
  readonly loading = signal(false);
  readonly error = signal<string | null>(null);
  readonly total = signal(0);
  readonly pageIndex = signal(0);
  readonly pageSize = 5;
  readonly columnas = ['posicion', 'usuario', 'cargo', 'rol', 'ocupacion'];

  ngOnInit(): void {
    this.load();
  }

  load(pageIndex = this.pageIndex()): void {
    this.loading.set(true);
    this.error.set(null);
    this.api.getTalentosSeguimiento(pageIndex, this.pageSize, 'ocupacion,desc').subscribe({
      next: (data) => {
        this.seguimientos.set(data.content);
        this.total.set(data.totalElements ?? data.content.length);
        this.loading.set(false);
      },
      error: () => {
        this.error.set(
          'No se pudieron cargar los seguimientos. Verifica que el backend esté activo.',
        );
        this.loading.set(false);
      },
    });
  }

  onPage(event: PageEvent): void {
    this.pageIndex.set(event.pageIndex);
    this.load(event.pageIndex);
  }

  posicionAbsoluta(index: number): number {
    return this.pageIndex() * this.pageSize + index + 1;
  }

  ocupacionPct(valor: number | null | undefined): number {
    if (valor === null || valor === undefined || Number.isNaN(valor)) {
      return 0;
    }
    return Math.max(0, Math.min(100, Math.round(valor)));
  }

  ocupacionClass(valor: number | null | undefined): string {
    const pct = this.ocupacionPct(valor);
    if (pct >= 100) {
      return 'progress-fill bg-danger';
    }
    if (pct >= 80) {
      return 'progress-fill bg-warning';
    }
    return 'progress-fill bg-accent';
  }

  posicionClass(posicion: number): string {
    const base =
      'inline-flex h-7 w-7 items-center justify-center rounded-full text-xs font-semibold';
    return posicion <= 3 ? `${base} bg-accent text-white` : `${base} bg-canvas-alt text-muted`;
  }
}
