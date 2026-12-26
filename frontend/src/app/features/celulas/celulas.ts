import { Component, DestroyRef, OnInit, computed, inject, signal } from '@angular/core';
import { FormBuilder, FormControl, ReactiveFormsModule } from '@angular/forms';
import { MatTableModule } from '@angular/material/table';
import { MatIconModule } from '@angular/material/icon';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatDialog } from '@angular/material/dialog';
import {
  Subject,
  catchError,
  debounceTime,
  distinctUntilChanged,
  map,
  merge,
  of,
  switchMap,
  tap,
} from 'rxjs';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { CelulaApi } from './celula-api';
import { Celula, CelulaChartData, CelulaFiltros, CelulaPage } from './celula.model';
import { CelulaFormDialog } from './form/celula-form-dialog';
import { ConfirmDialog } from '../../shared/confirm-dialog/confirm-dialog';
import { CelulaChart } from './chart/celula-chart/celula-chart';
import { Router } from '@angular/router';
import { TribuApi } from '../tribus/tribu-api';
import { Tribu } from '../tribus/tribu.model';
import { TalentoApi } from '../talentos/talentos-api';
import { Talento } from '../talentos/talento.model';

type ResultadoPeticion =
  { ok: true; data: CelulaPage; page: number } | { ok: false; page: number; message: string };

@Component({
  selector: 'app-celulas-feature',
  imports: [
    ReactiveFormsModule,
    MatTableModule,
    MatIconModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatPaginatorModule,
    CelulaChart,
  ],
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
  private readonly fb = inject(FormBuilder);
  private readonly destroyRef = inject(DestroyRef);

  private readonly peticiones$ = new Subject<{
    page: number;
    size: number;
    filtros: CelulaFiltros;
  }>();
  private readonly busqueda$ = new Subject<string>();
  private ultimaClave = '';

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

  readonly buscarControl = new FormControl('', { nonNullable: true });
  readonly filtrosForm = this.fb.group({
    tribu: new FormControl<number | null>(null),
    lider: new FormControl<number | null>(null),
    talentoRequeridoMin: new FormControl<number | null>(null),
    talentoRequeridoMax: new FormControl<number | null>(null),
  });
  readonly filtrosVigentes = signal<CelulaFiltros>({});
  readonly hayFiltrosActivos = computed(() => Object.keys(this.filtrosVigentes()).length > 0);

  private readonly nombresTribu = computed(
    () => new Map(this.tribus().map((tribu) => [tribu.id_tribu, tribu.nombre])),
  );
  private readonly nombresTalento = computed(
    () => new Map(this.talentos().map((talento) => [talento.id, talento.nombre])),
  );

  ngOnInit(): void {
    this.configurarFiltros();
    this.configurarPeticiones();
    this.aplicarFiltros();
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
    this.enviarPeticion(pageIndex, this.filtrosVigentes(), true);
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

  limpiarFiltros(): void {
    this.filtrosForm.reset(
      {
        tribu: null,
        lider: null,
        talentoRequeridoMin: null,
        talentoRequeridoMax: null,
      },
      { emitEvent: false },
    );
    if (this.buscarControl.value !== '') {
      this.buscarControl.setValue('');
    }
    this.aplicarFiltros();
  }

  openDetalle(cel: Celula): void {
    this.router.navigate(['/celula', cel.id_celula]);
  }

  openCreate(): void {
    this.dialog
      .open(CelulaFormDialog, {
        data: { celula: null },
        width: '640px',
        maxWidth: '95vw',
        maxHeight: '90vh',
      })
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
      .open(CelulaFormDialog, {
        data: { celula },
        width: '640px',
        maxWidth: '95vw',
        maxHeight: '90vh',
      })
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

  private configurarFiltros(): void {
    this.buscarControl.valueChanges
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((valor) => this.busqueda$.next(valor));

    this.busqueda$
      .pipe(
        debounceTime(300),
        map((valor) => valor.trim()),
        distinctUntilChanged(),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe(() => this.aplicarFiltros(false));

    const { tribu, lider, talentoRequeridoMin, talentoRequeridoMax } = this.filtrosForm.controls;

    merge(tribu.valueChanges, lider.valueChanges)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(() => this.aplicarFiltros());

    merge(talentoRequeridoMin.valueChanges, talentoRequeridoMax.valueChanges)
      .pipe(debounceTime(300), takeUntilDestroyed(this.destroyRef))
      .subscribe(() => this.aplicarFiltros());
  }

  private configurarPeticiones(): void {
    this.peticiones$
      .pipe(
        tap(() => {
          this.loading.set(true);
          this.error.set(null);
        }),
        switchMap(({ page, size, filtros }) =>
          this.api.getCelulasPaginadas(page, size, 'id_celula,asc', filtros).pipe(
            map((data) => ({ ok: true as const, data, page })),
            catchError(() =>
              of({
                ok: false as const,
                page,
                message: 'No se pudieron cargar las células. Verifica que el backend esté activo.',
              }),
            ),
          ),
        ),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe((resultado: ResultadoPeticion) => {
        if (!resultado.ok) {
          this.error.set(resultado.message);
          this.loading.set(false);
          return;
        }

        const data = resultado.data;
        const total = data.totalElements ?? data.content.length;

        // Si la página quedó vacía (p. ej. tras eliminar el último registro),
        // retrocede a la última página con contenido.
        if (data.content.length === 0 && total > 0 && resultado.page > 0) {
          this.load(resultado.page - 1);
          return;
        }

        this.celulas.set(data.content);
        this.total.set(total);
        this.pageIndex.set(data.number ?? resultado.page);
        this.loading.set(false);
      });
  }

  private aplicarFiltros(forzar = true): void {
    const filtros = this.construirFiltros();
    this.filtrosVigentes.set(filtros);
    this.pageIndex.set(0);
    this.enviarPeticion(0, filtros, forzar);
  }

  private enviarPeticion(pageIndex: number, filtros: CelulaFiltros, forzar: boolean): void {
    const clave = JSON.stringify({ pageIndex, size: this.pageSize(), filtros });
    if (!forzar && clave === this.ultimaClave) {
      return;
    }
    this.ultimaClave = clave;
    this.peticiones$.next({ page: pageIndex, size: this.pageSize(), filtros });
  }

  private construirFiltros(): CelulaFiltros {
    const raw = this.filtrosForm.getRawValue();
    const filtros: CelulaFiltros = {};
    const q = this.buscarControl.value.trim();
    if (q) {
      filtros.q = q;
    }
    if (raw.tribu != null) {
      filtros.tribu = raw.tribu;
    }
    if (raw.lider != null) {
      filtros.lider = raw.lider;
    }
    if (raw.talentoRequeridoMin != null && Number.isFinite(raw.talentoRequeridoMin)) {
      filtros.talentoRequeridoMin = raw.talentoRequeridoMin;
    }
    if (raw.talentoRequeridoMax != null && Number.isFinite(raw.talentoRequeridoMax)) {
      filtros.talentoRequeridoMax = raw.talentoRequeridoMax;
    }
    return filtros;
  }

  private notify(message: string, isError = false): void {
    this.snack.open(message, 'Cerrar', {
      duration: 3500,
      panelClass: isError ? 'snack-error' : 'snack-success',
    });
  }
}
