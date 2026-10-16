import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { MatTableModule } from '@angular/material/table';
import { MatIconModule } from '@angular/material/icon';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatDialog } from '@angular/material/dialog';
import { IniciativaApi } from './iniciativa-api';
import { Iniciativa } from './iniciativa.model';
import { IniciativaFormDialog } from './form/iniciativa-form-dialog';
import { ConfirmDialog } from '../../shared/confirm-dialog/confirm-dialog';
import {IniciativaChart} from "./chart/iniciativa-chart/iniciativa-chart"
@Component({
  selector: 'app-iniciativas-feature',
  imports: [DatePipe, MatTableModule, MatIconModule,IniciativaChart],
  templateUrl: './iniciativas.html',
  styleUrl: './iniciativas.css',
})
export class IniciativasFeature implements OnInit {
  private readonly api = inject(IniciativaApi);
  private readonly snack = inject(MatSnackBar);
  private readonly dialog = inject(MatDialog);


  readonly iniciativas = signal<Iniciativa[]>([]);
  readonly loading = signal(false);
  readonly error = signal<string | null>(null);
  readonly columnas = [
    'id_planview',
    'nombre',
    'estado',
    'celula',
    'talento',
    'fecha_inicio',
    'fecha_fin',
    'acciones',
  ];

  ngOnInit(): void {
    this.load();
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
        this.error.set('No se pudieron cargar las iniciativas. Verifica que el backend esté activo.');
        this.loading.set(false);
      },
    });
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
    const key = (estado ?? '').toLowerCase();
    if (key.includes('complet') || key.includes('cerrad')) {
      return 'badge bg-success/10 text-success';
    }
    if (key.includes('riesgo') || key.includes('cancel')) {
      return 'badge bg-danger/10 text-danger';
    }
    if (key.includes('progreso') || key.includes('activ')) {
      return 'badge bg-accent-soft text-accent';
    }
    return 'badge bg-canvas-alt text-muted';
  }

  private notify(message: string, isError = false): void {
    this.snack.open(message, 'Cerrar', {
      duration: 3500,
      panelClass: isError ? 'snack-error' : 'snack-success',
    });
  }
}
