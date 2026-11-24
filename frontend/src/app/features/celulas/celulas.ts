import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { MatTableModule } from '@angular/material/table';
import { MatIconModule } from '@angular/material/icon';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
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
  imports: [MatTableModule, MatIconModule, MatPaginatorModule, CelulaChart],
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
  readonly total = signal(0);
  readonly pageIndex = signal(0);
  readonly pageSize = signal(10);
  readonly pageSizeOptions = [5, 10, 20, 50];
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
    this.cargarConteo();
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

  load(pageIndex = this.pageIndex()): void {
    this.loading.set(true);
    this.error.set(null);

    this.api.getCelulasPaginadas(pageIndex, this.pageSize()).subscribe({
      next: (data) => {
        const total = data.totalElements ?? data.content.length;

        // Si la página quedó vacía (p. ej. tras eliminar el último registro),
        // retrocede a la última página con contenido.
        if (data.content.length === 0 && total > 0 && pageIndex > 0) {
          this.load(pageIndex - 1);
          return;
        }

        this.celulas.set(data.content);
        this.total.set(total);
        this.pageIndex.set(data.number ?? pageIndex);
        this.loading.set(false);
      },
      error: () => {
        this.error.set('No se pudieron cargar las células. Verifica que el backend esté activo.');
        this.loading.set(false);
      },
    });
  }

  cargarConteo(): void {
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

  onPage(event: PageEvent): void {
    if (event.pageSize !== this.pageSize()) {
      this.pageSize.set(event.pageSize);
      this.pageIndex.set(0);
      this.load(0);
      return;
    }

    this.pageIndex.set(event.pageIndex);
    this.load(event.pageIndex);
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
          // El listado se ordena por id ascendente: la nueva célula queda al final.
          this.load(Math.floor(this.total() / this.pageSize()));
          this.cargarConteo();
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
            this.cargarConteo();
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
