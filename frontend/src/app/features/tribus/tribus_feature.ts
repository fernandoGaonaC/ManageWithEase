import { Component, OnInit, inject, signal } from '@angular/core';
import { MatTableModule } from '@angular/material/table';
import { MatIconModule } from '@angular/material/icon';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatDialog } from '@angular/material/dialog';
import { TribuApi } from './tribu-api';
import { Tribu } from './tribu.model';
import { TribuFormDialog } from './tribu-form-dialog';
import { ConfirmDialog } from '../../shared/confirm-dialog/confirm-dialog';

@Component({
  selector: 'app-tribus-feature',
  imports: [MatTableModule, MatIconModule],
  templateUrl: './tribus_feature.html',
  styleUrl: './tribus_feature.css',
})
export class TribusFeature implements OnInit {
  private readonly api = inject(TribuApi);
  private readonly snack = inject(MatSnackBar);
  private readonly dialog = inject(MatDialog);

  readonly tribus = signal<Tribu[]>([]);
  readonly loading = signal(false);
  readonly error = signal<string | null>(null);
  readonly columns = ['id_tribu', 'nombre', 'acciones'];

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.error.set(null);
    this.api.getTribus().subscribe({
      next: (data) => {
        this.tribus.set(data);
        this.loading.set(false);
      },
      error: () => {
        this.error.set('No se pudieron cargar las tribus. Verifica que el backend esté activo.');
        this.loading.set(false);
      },
    });
  }

  openCreate(): void {
    this.dialog
      .open(TribuFormDialog, { data: { tribu: null }, width: '560px', maxWidth: '95vw', maxHeight: '90vh' })
      .afterClosed()
      .subscribe((saved) => {
        if (saved) {
          this.notify('Tribu creada correctamente.');
          this.load();
        }
      });
  }

  openEdit(tribu: Tribu): void {
    this.dialog
      .open(TribuFormDialog, { data: { tribu }, width: '560px', maxWidth: '95vw', maxHeight: '90vh' })
      .afterClosed()
      .subscribe((saved) => {
        if (saved) {
          this.notify('Tribu actualizada correctamente.');
          this.load();
        }
      });
  }

  remove(tribu: Tribu): void {
    this.dialog
      .open(ConfirmDialog, {
        data: {
          title: 'Eliminar tribu',
          message: `¿Seguro que deseas eliminar la tribu "${tribu.nombre}"? Esta acción no se puede deshacer.`,
        },
      })
      .afterClosed()
      .subscribe((confirmed) => {
        if (!confirmed) {
          return;
        }
        this.api.delete(tribu.id_tribu).subscribe({
          next: () => {
            this.notify('Tribu eliminada.');
            this.load();
          },
          error: () => this.notify('No se pudo eliminar la tribu.', true),
        });
      });
  }

  private notify(message: string, isError = false): void {
    this.snack.open(message, 'Cerrar', {
      duration: 3500,
      panelClass: isError ? 'snack-error' : 'snack-success',
    });
  }
}
