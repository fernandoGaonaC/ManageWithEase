import { Component, DestroyRef, OnInit, computed, inject, signal } from '@angular/core';
import { DatePipe, PercentPipe } from '@angular/common';
import { FormBuilder, FormControl, ReactiveFormsModule } from '@angular/forms';
import { Router } from '@angular/router';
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
import { IniciativaApi } from './iniciativa-api';
import { Iniciativa, IniciativaFiltros, IniciativaPage } from './iniciativa.model';
import { IniciativaFormDialog } from './form/iniciativa-form-dialog';
import { ConfirmDialog } from '../../shared/confirm-dialog/confirm-dialog';
import { estadoBadgeClass } from '../../shared/estado-badge';
import { IniciativaChart } from './chart/iniciativa-chart/iniciativa-chart';
import { CelulaApi } from '../celulas/celula-api';
import { Celula } from '../celulas/celula.model';
import { TalentoApi } from '../talentos/talentos-api';
import { Talento } from '../talentos/talento.model';
import { CatalogoApi } from '../configuracion/catalogo-api';
import { CatalogoOpcion } from '../configuracion/catalogo.model';

type ResultadoPeticion =
  { ok: true; data: IniciativaPage; page: number } | { ok: false; page: number; message: string };

@Component({
  selector: 'app-iniciativas-feature',
  imports: [
    DatePipe,
    PercentPipe,
    ReactiveFormsModule,
    MatTableModule,
    MatIconModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatPaginatorModule,
    IniciativaChart,
  ],
  templateUrl: './iniciativas.html',
  styleUrl: './iniciativas.css',
})
export class IniciativasFeature implements OnInit {
  private readonly api = inject(IniciativaApi);
  private readonly celulaApi = inject(CelulaApi);
  private readonly talentoApi = inject(TalentoApi);
  private readonly catalogoApi = inject(CatalogoApi);
  private readonly snack = inject(MatSnackBar);
  private readonly dialog = inject(MatDialog);
  private readonly router = inject(Router);
  private readonly fb = inject(FormBuilder);
  private readonly destroyRef = inject(DestroyRef);

  private readonly peticiones$ = new Subject<{
    page: number;
    size: number;
    filtros: IniciativaFiltros;
  }>();
  private readonly busqueda$ = new Subject<string>();
  private ultimaClave = '';

  readonly iniciativas = signal<Iniciativa[]>([]);
  readonly todasLasIniciativas = signal<Iniciativa[]>([]);
  readonly celulas = signal<Celula[]>([]);
  readonly talentos = signal<Talento[]>([]);
  readonly estados = signal<CatalogoOpcion[]>([]);
  readonly loading = signal(false);
  readonly error = signal<string | null>(null);
  readonly total = signal(0);
  readonly pageIndex = signal(0);
  readonly pageSize = signal(10);
  readonly pageSizeOptions = [5, 10, 20, 50];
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

  readonly buscarControl = new FormControl('', { nonNullable: true });
  readonly filtrosForm = this.fb.group({
    estados: new FormControl<string[]>([], { nonNullable: true }),
    celula: new FormControl<number | null>(null),
    lider: new FormControl<number | null>(null),
  });
  readonly filtrosVigentes = signal<IniciativaFiltros>({});
  readonly hayFiltrosActivos = computed(() => Object.keys(this.filtrosVigentes()).length > 0);

  private readonly nombresCelula = computed(
    () => new Map(this.celulas().map((celula) => [celula.id_celula, celula.nombre])),
  );
  private readonly nombresTalento = computed(
    () => new Map(this.talentos().map((talento) => [talento.id, talento.nombre])),
  );

  ngOnInit(): void {
    this.configurarFiltros();
    this.configurarPeticiones();
    this.aplicarFiltros();
    this.cargarGrafico();
    this.celulaApi.getCelulas().subscribe({
      next: (data) => this.celulas.set(data),
    });
    this.talentoApi.getTalentos().subscribe({
      next: (data) => this.talentos.set(data),
    });
    this.catalogoApi.listar('ESTADO_INICIATIVA').subscribe({
      next: (data) => this.estados.set(data),
      error: () => this.estados.set([]),
    });
  }

  celulaNombre(iniciativa: Iniciativa): string {
    return this.nombresCelula().get(iniciativa.id_celula) ?? `Célula #${iniciativa.id_celula}`;
  }

  talentoNombre(iniciativa: Iniciativa): string {
    return this.nombresTalento().get(iniciativa.id_talento) ?? `Talento #${iniciativa.id_talento}`;
  }

  load(pageIndex = this.pageIndex()): void {
    this.enviarPeticion(pageIndex, this.filtrosVigentes(), true);
  }

  /**
   * El gráfico resume todas las iniciativas por estado, no solo la página
   * visible, así que se alimenta con un listado completo aparte.
   */
  cargarGrafico(): void {
    this.api.getIniciativas().subscribe({
      next: (data) => this.todasLasIniciativas.set(data),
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
        estados: [],
        celula: null,
        lider: null,
      },
      { emitEvent: false },
    );
    if (this.buscarControl.value !== '') {
      this.buscarControl.setValue('');
    }
    this.aplicarFiltros();
  }

  openDetalle(iniciativa: Iniciativa): void {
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
          // El listado se ordena por id ascendente: la nueva iniciativa queda al final.
          this.load(Math.floor(this.total() / this.pageSize()));
          this.cargarGrafico();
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
          this.cargarGrafico();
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
            this.cargarGrafico();
          },
          error: () => this.notify('No se pudo eliminar la iniciativa.', true),
        });
      });
  }

  estadoClass(estado: string): string {
    return estadoBadgeClass(estado);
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

    const { estados, celula, lider } = this.filtrosForm.controls;

    merge(estados.valueChanges, celula.valueChanges, lider.valueChanges)
      .pipe(takeUntilDestroyed(this.destroyRef))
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
          this.api.getIniciativasPaginadas(page, size, 'id,asc', filtros).pipe(
            map((data) => ({ ok: true as const, data, page })),
            catchError((error: { error?: { message?: string } }) =>
              of({
                ok: false as const,
                page,
                message:
                  error?.error?.message ??
                  'No se pudieron cargar las iniciativas. Verifica que el backend esté activo.',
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

        this.iniciativas.set(data.content);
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

  private enviarPeticion(pageIndex: number, filtros: IniciativaFiltros, forzar: boolean): void {
    const clave = JSON.stringify({ pageIndex, size: this.pageSize(), filtros });
    if (!forzar && clave === this.ultimaClave) {
      return;
    }
    this.ultimaClave = clave;
    this.peticiones$.next({ page: pageIndex, size: this.pageSize(), filtros });
  }

  private construirFiltros(): IniciativaFiltros {
    const raw = this.filtrosForm.getRawValue();
    const filtros: IniciativaFiltros = {};
    const q = this.buscarControl.value.trim();
    if (q) {
      filtros.q = q;
    }
    const estados = (raw.estados ?? []).map((valor) => valor?.trim()).filter(Boolean) as string[];
    if (estados.length > 0) {
      filtros.estados = estados;
    }
    if (raw.celula != null) {
      filtros.celula = raw.celula;
    }
    if (raw.lider != null) {
      filtros.lider = raw.lider;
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
