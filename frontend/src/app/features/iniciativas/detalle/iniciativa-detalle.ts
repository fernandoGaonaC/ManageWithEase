import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';
import { IniciativaApi } from '../iniciativa-api';
import { Iniciativa } from '../iniciativa.model';
import { DetalleInfo } from '../detalle-info/detalle-info';
import { estadoBadgeClass } from '../../../shared/estado-badge';

@Component({
  selector: 'app-iniciativa-detalle',
  imports: [DatePipe, MatIconModule, DetalleInfo],
  styleUrl: './iniciativa-detalle.css',
  templateUrl: './iniciativa-detalle.html',
})
export class IniciativaDetalle implements OnInit {
  private readonly api = inject(IniciativaApi);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);

  readonly id = signal(0);
  readonly iniciativa = signal<Iniciativa | null>(null);
  readonly loading = signal(false);
  readonly error = signal<string | null>(null);

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    if (!id) {
      this.error.set('Iniciativa no válida.');
      return;
    }
    this.id.set(id);
    this.load(id);
  }

  load(id: number): void {
    this.loading.set(true);
    this.error.set(null);
    this.api.getIniciativa(id).subscribe({
      next: (data) => {
        this.iniciativa.set(data);
        this.loading.set(false);
      },
      error: () => {
        this.error.set('No se pudo cargar la iniciativa. Verifica que el backend esté activo.');
        this.loading.set(false);
      },
    });
  }

  volver(): void {
    this.router.navigate(['/iniciativas']);
  }

  estadoClass(estado: string): string {
    return estadoBadgeClass(estado);
  }
}
