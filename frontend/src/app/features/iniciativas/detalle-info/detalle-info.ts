import { Component, OnInit, computed, effect, inject, input, signal } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import { MatTableModule } from '@angular/material/table';
import { MatIconModule } from '@angular/material/icon';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatDialog } from '@angular/material/dialog';
import { DetalleApi } from './detalle-api';
import { Detalle } from './detalle.model';
import { DetalleFormDialog } from './form/detalle-form-dialog';
import { ConfirmDialog } from '../../../shared/confirm-dialog/confirm-dialog';
import { TalentoApi } from '../../talentos/talentos-api';
import { Talento } from '../../talentos/talento.model';

@Component({
  selector: 'app-detalle-info',
  imports: [DecimalPipe, MatTableModule, MatIconModule],
  styleUrl: './detalle-info.css',
  templateUrl: './detalle-info.html',
})
export class DetalleInfo implements OnInit {
  private readonly api = inject(DetalleApi);
  private readonly talentoApi = inject(TalentoApi);
  private readonly snack = inject(MatSnackBar);
  private readonly dialog = inject(MatDialog);

  readonly idIniciativa = input.required<number>();

  readonly detalles = signal<Detalle[]>([]);
  readonly talentos = signal<Talento[]>([]);
  readonly loading = signal(false);
  readonly error = signal<string | null>(null);
  readonly columnas = ['usuario', 'porcentaje_participacion', 'carga_real', 'acciones'];

  private readonly nombresPorUsuario = computed(() => {
    const map = new Map<string, string>();
    this.talentos().forEach((talento) => map.set(talento.usuario, talento.nombre));
    return map;
  });

  constructor() {
    effect(() => {
      const id = this.idIniciativa();
      this.load(id);
    });
  }

  ngOnInit(): void {
    this.talentoApi.getTalentos().subscribe({
      next: (data) => this.talentos.set(data),
    });
  }

  talentoNombre(usuario: string): string {
    return this.nombresPorUsuario().get(usuario) ?? usuario;
  }

  load(idIniciativa: number = this.idIniciativa()): void {
    this.loading.set(true);
    this.error.set(null);
    this.api.getDetalles(idIniciativa).subscribe({
      next: (data) => {
        this.detalles.set(data);
        this.loading.set(false);
      },
      error: () => {
        this.error.set('No se pudieron cargar los detalles. Verifica que el backend esté activo.');
        this.loading.set(false);
      },
    });
  }

  openCreate(): void {
    this.dialog
      .open(DetalleFormDialog, {
        data: { detalle: null, idIniciativa: this.idIniciativa() },
        width: '640px',
        maxWidth: '95vw',
        maxHeight: '90vh',
      })
      .afterClosed()
      .subscribe((saved) => {
        if (saved) {
          this.notify('Detalle creado correctamente.');
          this.load();
        }
      });
  }

  openEdit(detalle: Detalle): void {
    this.dialog
      .open(DetalleFormDialog, {
        data: { detalle, idIniciativa: this.idIniciativa() },
        width: '640px',
        maxWidth: '95vw',
        maxHeight: '90vh',
      })
      .afterClosed()
      .subscribe((saved) => {
        if (saved) {
          this.notify('Detalle actualizado correctamente.');
          this.load();
        }
      });
  }

  remove(detalle: Detalle): void {
    this.dialog
      .open(ConfirmDialog, {
        data: {
          title: 'Eliminar detalle',
          message: `¿Seguro que deseas eliminar la asignación de "${this.talentoNombre(detalle.usuario)}"?`,
        },
      })
      .afterClosed()
      .subscribe((confirmed) => {
        if (!confirmed) {
          return;
        }
        this.api.delete(detalle.id).subscribe({
          next: () => {
            this.notify('Detalle eliminado.');
            this.load();
          },
          error: () => this.notify('No se pudo eliminar el detalle.', true),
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
