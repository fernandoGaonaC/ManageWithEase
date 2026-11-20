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
import { IniciativaApi } from '../iniciativa-api';
import { Iniciativa } from '../iniciativa.model';

@Component({
  selector: 'app-detalle-info',
  imports: [DecimalPipe, MatTableModule, MatIconModule],
  styleUrl: './detalle-info.css',
  templateUrl: './detalle-info.html',
})
export class DetalleInfo implements OnInit {
  private readonly api = inject(DetalleApi);
  private readonly talentoApi = inject(TalentoApi);
  private readonly iniciativaApi = inject(IniciativaApi);
  private readonly snack = inject(MatSnackBar);
  private readonly dialog = inject(MatDialog);

  readonly idIniciativa = input.required<number>();

  readonly detalles = signal<Detalle[]>([]);
  readonly talentos = signal<Talento[]>([]);
  readonly iniciativa = signal<Iniciativa | null>(null);
  readonly loading = signal(false);
  readonly error = signal<string | null>(null);
  readonly columnas = ['id_talento', 'porcentaje_participacion', 'carga_real', 'acciones'];

  readonly personasPermitidas = computed(() => this.iniciativa()?.personas ?? null);

  readonly puedeAgregar = computed(() => {
    const personas = this.personasPermitidas();
    return personas == null || this.detalles().length < personas;
  });

  private readonly nombresPorId = computed(() => {
    const map = new Map<number, string>();
    this.talentos().forEach((talento) => map.set(talento.id, talento.nombre));
    return map;
  });

  private readonly usuariosPorId = computed(() => {
    const map = new Map<number, string>();
    this.talentos().forEach((talento) => map.set(talento.id, talento.usuario));
    return map;
  });

  constructor() {
    effect(() => {
      const id = this.idIniciativa();
      this.loadIniciativa(id);
      this.load(id);
    });
  }

  ngOnInit(): void {
    this.talentoApi.getTalentos().subscribe({
      next: (data) => this.talentos.set(data),
    });
  }

  talentoNombre(idTalento: number): string {
    return this.nombresPorId().get(idTalento) ?? `Talento #${idTalento}`;
  }

  talentoUsuario(idTalento: number): string {
    return this.usuariosPorId().get(idTalento) ?? '';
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

  private loadIniciativa(idIniciativa: number): void {
    this.iniciativaApi.getIniciativa(idIniciativa).subscribe({
      next: (data) => this.iniciativa.set(data),
      error: () => this.iniciativa.set(null),
    });
  }

  openCreate(): void {
    if (!this.puedeAgregar()) {
      this.notify('La iniciativa ya alcanzó la cantidad de personas permitida.', true);
      return;
    }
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
          message: `¿Seguro que deseas eliminar la asignación de "${this.talentoNombre(detalle.id_talento)}"?`,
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
