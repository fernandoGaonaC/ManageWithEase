import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { MatTableModule } from '@angular/material/table';
import { MatIconModule } from '@angular/material/icon';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatDialog } from '@angular/material/dialog';
import { CelulaApi } from './celula-api';
import { Celula, CelulaChartData } from './celula.model';
import { CelulaFormDialog } from './form/celula-form-dialog';
import { ConfirmDialog } from '../../shared/confirm-dialog/confirm-dialog';
import { CelulaChart } from './chart/celula-chart/celula-chart';
import { Router } from '@angular/router';
import { TribuApi } from '../tribus/tribu-api';
import { Tribu } from '../tribus/tribu.model';
import { TalentoApi } from '../talentos/talentos-api';
import { Talento } from '../talentos/talento.model';

@Component({
  selector: 'app-celulas-feature',
  imports: [MatTableModule, MatIconModule, CelulaChart],
  templateUrl: './celulas.html',
  styleUrl: './celulas.css',
})
export class CelulasFeature implements OnInit {
  private readonly api = inject(CelulaApi);
  private readonly tribuApi = inject(TribuApi);
  private readonly talentoApi = inject(TalentoApi);
  private readonly snack = inject(MatSnackBar);
  private readonly dialog = inject(MatDialog);
  private readonly router = inject(Router);
  readonly celulas = signal<Celula[]>([]);
  readonly tribus = signal<Tribu[]>([]);
  readonly talentos = signal<Talento[]>([]);
  readonly loading = signal(false);
  readonly error = signal<string | null>(null);
  readonly columns = ['id_celula', 'nombre', 'tribu', 'lider', 'talento_requerido', 'acciones'];
  readonly dataFormateada = signal<CelulaChartData[]>([]);

  private readonly nombresTribu = computed(
    () => new Map(this.tribus().map((tribu) => [tribu.id_tribu, tribu.nombre])),
  );
  private readonly nombresTalento = computed(
    () => new Map(this.talentos().map((talento) => [talento.id, talento.nombre])),
  );

  ngOnInit(): void {
    this.load();
    this.tribuApi.getTribus().subscribe({
      next: (data) => this.tribus.set(data),
    });
    this.talentoApi.getTalentos().subscribe({
      next: (data) => this.talentos.set(data),
    });
  }

  tribuNombre(celula: Celula): string {
    return this.nombresTribu().get(celula.id_tribu) ?? `Tribu #${celula.id_tribu}`;
  }

  liderNombre(celula: Celula): string {
    if (celula.id_lider == null) {
      return 'Sin líder';
    }
    return this.nombresTalento().get(celula.id_lider) ?? `Talento #${celula.id_lider}`;
  }

  load(): void {
    this.loading.set(true);
    this.error.set(null);

    this.api.getCelulas().subscribe({
      next: (data) => {
        this.celulas.set(data);
        this.loading.set(false);
      },
      error: () => {
        this.error.set('No se pudieron cargar las células. Verifica que el backend esté activo.');
        this.loading.set(false);
      },
    });

    this.api.getConteo().subscribe({
      next: (data) => {
        const formateado: CelulaChartData[] = data.map((item) => ({
          name: item.nombreCelula,
          value: item.totalTalentos,
        }));
        this.dataFormateada.set(formateado);
      },
    });
  }

  openDetalle(cel: Celula): void {
    this.router.navigate(['/celula', cel.id_celula]);
  }

  openCreate(): void {
    this.dialog
      .open(CelulaFormDialog, { data: { celula: null }, width: '640px', maxWidth: '95vw', maxHeight: '90vh' })
      .afterClosed()
      .subscribe((saved) => {
        if (saved) {
          this.notify('Célula creada correctamente.');
          this.load();
        }
      });
  }

  openEdit(celula: Celula): void {
    this.dialog
      .open(CelulaFormDialog, { data: { celula }, width: '640px', maxWidth: '95vw', maxHeight: '90vh' })
      .afterClosed()
      .subscribe((saved) => {
        if (saved) {
          this.notify('Célula actualizada correctamente.');
          this.load();
        }
      });
  }

  remove(celula: Celula): void {
    this.dialog
      .open(ConfirmDialog, {
        data: {
          title: 'Eliminar célula',
          message: `¿Seguro que deseas eliminar la célula "${celula.nombre}"? Esta acción no se puede deshacer.`,
        },
      })
      .afterClosed()
      .subscribe((confirmed) => {
        if (!confirmed) {
          return;
        }
        this.api.delete(celula.id_celula).subscribe({
          next: () => {
            this.notify('Célula eliminada.');
            this.load();
          },
          error: () => this.notify('No se pudo eliminar la célula.', true),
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
