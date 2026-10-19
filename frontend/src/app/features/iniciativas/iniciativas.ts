import { Component, OnInit, inject, signal } from '@angular/core';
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
@Component({
  selector: 'app-iniciativas-feature',
  imports: [DatePipe, PercentPipe, MatTableModule, MatIconModule, IniciativaChart],
  templateUrl: './iniciativas.html',
  styleUrl: './iniciativas.css',
})
export class IniciativasFeature implements OnInit {
  private readonly api = inject(IniciativaApi);
  private readonly snack = inject(MatSnackBar);
  private readonly dialog = inject(MatDialog);
  private readonly router = inject(Router);

  readonly iniciativas = signal<Iniciativa[]>([]);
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
