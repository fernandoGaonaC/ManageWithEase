import { Component, OnInit, computed, effect, inject, input, signal } from '@angular/core';
import { MatTableModule } from '@angular/material/table';
import { MatIconModule } from '@angular/material/icon';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatDialog } from '@angular/material/dialog';
import { TalentoCelulaApi } from '../talento-celula-api';
import { TalentoCelula } from '../talento-celula.model';
import { TalentoCelulaFormDialog } from '../form/talento-celula-form-dialog';
import { ConfirmDialog } from '../../../../shared/confirm-dialog/confirm-dialog';
import { TalentoApi } from '../../../talentos/talentos-api';
import { Talento } from '../../../talentos/talento.model';

@Component({
  selector: 'app-celula-detalle',
  imports: [MatTableModule, MatIconModule],
  styleUrl: './celula-detalle.css',
  templateUrl: './celula-detalle.html',
})
export class CelulaDetalle implements OnInit {
  private readonly api = inject(TalentoCelulaApi);
  private readonly talentoApi = inject(TalentoApi);
  private readonly snack = inject(MatSnackBar);
  private readonly dialog = inject(MatDialog);

  readonly idCelula = input.required<number>();

  readonly talentosCelula = signal<TalentoCelula[]>([]);
  readonly talentos = signal<Talento[]>([]);
  readonly loading = signal(false);
  readonly error = signal<string | null>(null);
  readonly columnas = ['talento', 'rol_celula', 'acciones'];

  private readonly talentosPorId = computed(
    () => new Map(this.talentos().map((talento) => [talento.id, talento])),
  );

  constructor() {
    effect(() => {
      const id = this.idCelula();
      this.load(id);
    });
  }

  ngOnInit(): void {
    this.talentoApi.getTalentos().subscribe({
      next: (data) => this.talentos.set(data),
    });
  }

  talentoNombre(tc: TalentoCelula): string {
    return this.talentosPorId().get(tc.id_talento)?.nombre ?? `Talento #${tc.id_talento}`;
  }

  talentoUsuario(tc: TalentoCelula): string {
    return this.talentosPorId().get(tc.id_talento)?.usuario ?? '';
  }

  load(idCelula: number = this.idCelula()): void {
    this.loading.set(true);
    this.error.set(null);
    this.api.getTalentosByCelula(idCelula).subscribe({
      next: (data) => {
        this.talentosCelula.set(data);
        this.loading.set(false);
      },
      error: () => {
        this.error.set(
          'No se pudieron cargar los integrantes. Verifica que el backend esté activo.',
        );
        this.loading.set(false);
      },
    });
  }

  openCreate(): void {
    this.dialog
      .open(TalentoCelulaFormDialog, {
        data: { talentoCelula: null, idCelula: this.idCelula() },
        width: '560px',
        maxWidth: '95vw',
        maxHeight: '90vh',
      })
      .afterClosed()
      .subscribe((saved) => {
        if (saved) {
          this.notify('Integrante añadido correctamente.');
          this.load();
        }
      });
  }

  remove(talentoCelula: TalentoCelula): void {
    this.dialog
      .open(ConfirmDialog, {
        data: {
          title: 'Eliminar integrante',
          message: `¿Seguro que deseas eliminar a "${this.talentoNombre(talentoCelula)}" de esta célula?`,
        },
      })
      .afterClosed()
      .subscribe((confirmed) => {
        if (!confirmed) {
          return;
        }
        this.api.delete(talentoCelula.id).subscribe({
          next: () => {
            this.notify('Integrante eliminado.');
            this.load();
          },
          error: () => this.notify('No se pudo eliminar el integrante.', true),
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
