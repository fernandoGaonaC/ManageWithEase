import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { DatePipe, PercentPipe } from '@angular/common';
import { Router } from '@angular/router';
import { MatTableModule } from '@angular/material/table';
import { MatIconModule } from '@angular/material/icon';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatDialog } from '@angular/material/dialog';
import { IniciativaApi } from './iniciativa-api';
import { Iniciativa } from './iniciativa.model';
import { IniciativaFormDialog } from './form/iniciativa-form-dialog';
import { ConfirmDialog } from '../../shared/confirm-dialog/confirm-dialog';
import { estadoBadgeClass } from '../../shared/estado-badge';
import { IniciativaChart } from './chart/iniciativa-chart/iniciativa-chart';
import { CelulaApi } from '../celulas/celula-api';
import { Celula } from '../celulas/celula.model';
import { TalentoApi } from '../talentos/talentos-api';
import { Talento } from '../talentos/talento.model';
@Component({
  selector: 'app-iniciativas-feature',
  imports: [DatePipe, PercentPipe, MatTableModule, MatIconModule, IniciativaChart],
  templateUrl: './iniciativas.html',
  styleUrl: './iniciativas.css',
})
export class IniciativasFeature implements OnInit {
  private readonly api = inject(IniciativaApi);
  private readonly celulaApi = inject(CelulaApi);
  private readonly talentoApi = inject(TalentoApi);
  private readonly snack = inject(MatSnackBar);
  private readonly dialog = inject(MatDialog);
  private readonly router = inject(Router);

  readonly iniciativas = signal<Iniciativa[]>([]);
  readonly celulas = signal<Celula[]>([]);
  readonly talentos = signal<Talento[]>([]);
  readonly loading = signal(false);
  readonly error = signal<string | null>(null);
  readonly columnas = [
    'id_planview',
    'nombre',
    'estado',
    'porcentaje_proyecto',
    'celula',
    'talento',
    'fecha_inicio',
    'fecha_fin',
    'acciones',
  ];

  private readonly nombresCelula = computed(
    () => new Map(this.celulas().map((celula) => [celula.id_celula, celula.nombre])),
  );
  private readonly nombresTalento = computed(
    () => new Map(this.talentos().map((talento) => [talento.id, talento.nombre])),
  );

  ngOnInit(): void {
    this.load();
    this.celulaApi.getCelulas().subscribe({
      next: (data) => this.celulas.set(data),
    });
    this.talentoApi.getTalentos().subscribe({
      next: (data) => this.talentos.set(data),
    });
  }

  celulaNombre(iniciativa: Iniciativa): string {
    return this.nombresCelula().get(iniciativa.id_celula) ?? `Célula #${iniciativa.id_celula}`;
  }

  talentoNombre(iniciativa: Iniciativa): string {
    return this.nombresTalento().get(iniciativa.id_talento) ?? `Talento #${iniciativa.id_talento}`;
  }

  load(): void {
    this.loading.set(true);
    this.error.set(null);
    this.api.getIniciativas().subscribe({
      next: (data) => {
        this.iniciativas.set(data);
        this.loading.set(false);
      },
      error: () => {
        this.error.set(
          'No se pudieron cargar las iniciativas. Verifica que el backend esté activo.',
        );
        this.loading.set(false);
      },
    });
  }

  openDetalle(iniciativa: Iniciativa): void {
    console.log('flag');
    this.router.navigate(['/iniciativas', iniciativa.id_planview]);
  }

  openCreate(): void {
    this.dialog
      .open(IniciativaFormDialog, {
        data: { iniciativa: null },
        width: '720px',
        maxWidth: '95vw',
        maxHeight: '90vh',
      })
      .afterClosed()
      .subscribe((saved) => {
        if (saved) {
          this.notify('Iniciativa creada correctamente.');
          this.load();
        }
      });
  }

  openEdit(iniciativa: Iniciativa): void {
    this.dialog
      .open(IniciativaFormDialog, {
        data: { iniciativa },
        width: '720px',
        maxWidth: '95vw',
        maxHeight: '90vh',
      })
      .afterClosed()
      .subscribe((saved) => {
        if (saved) {
          this.notify('Iniciativa actualizada correctamente.');
          this.load();
        }
      });
  }

  remove(iniciativa: Iniciativa): void {
    this.dialog
      .open(ConfirmDialog, {
        data: {
          title: 'Eliminar iniciativa',
          message: `¿Seguro que deseas eliminar la iniciativa "${iniciativa.nombre}"? Esta acción no se puede deshacer.`,
        },
      })
      .afterClosed()
      .subscribe((confirmed) => {
        if (!confirmed) {
          return;
        }
        this.api.delete(iniciativa.id_planview).subscribe({
          next: () => {
            this.notify('Iniciativa eliminada.');
            this.load();
          },
          error: () => this.notify('No se pudo eliminar la iniciativa.', true),
        });
      });
  }

  estadoClass(estado: string): string {
    return estadoBadgeClass(estado);
  }

  private notify(message: string, isError = false): void {
    this.snack.open(message, 'Cerrar', {
      duration: 3500,
      panelClass: isError ? 'snack-error' : 'snack-success',
    });
  }
}
