import { Component, DestroyRef, OnInit, computed, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { DecimalPipe } from '@angular/common';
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
import { TalentoApi } from './talentos-api';
import { Talento, TalentoFiltros, TalentoPage } from './talento.model';
import { TalentoFormDialog } from './talento-form-dialog';
import { ConfirmDialog } from '../../shared/confirm-dialog/confirm-dialog';
import { Router } from '@angular/router';
import { OcupacionEmpresaResumen } from '../dashboard/ocupacion-empresa.model';
import { API_BASE_URL } from '../../core/api.config';
import { OcupacionEmpresaChart } from './chart/ocupacion-empresa-chart/ocupacion-empresa-chart';

type ResultadoPeticion =
  { ok: true; data: TalentoPage; page: number } | { ok: false; page: number; message: string };

@Component({
  selector: 'app-talentos-feature',
  imports: [
    DecimalPipe,
    ReactiveFormsModule,
    MatTableModule,
    MatIconModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatPaginatorModule,
    OcupacionEmpresaChart,
  ],
  templateUrl: './talentos.html',
  styleUrl: './talentos.css',
})
export class TalentosFeature implements OnInit {
  private readonly api = inject(TalentoApi);
  private readonly http = inject(HttpClient);
  private readonly snack = inject(MatSnackBar);
  private readonly dialog = inject(MatDialog);
  private readonly router = inject(Router);
  private readonly fb = inject(FormBuilder);
  private readonly destroyRef = inject(DestroyRef);

  private readonly peticiones$ = new Subject<{
    page: number;
    size: number;
    filtros: TalentoFiltros;
  }>();
  private readonly busqueda$ = new Subject<string>();
  private ultimaClave = '';

  readonly talentos = signal<Talento[]>([]);
  readonly loading = signal(false);
  readonly error = signal<string | null>(null);
  readonly total = signal(0);
  readonly pageIndex = signal(0);
  readonly pageSize = signal(10);
  readonly pageSizeOptions = [5, 10, 20, 50];
  readonly columns = [
    'usuario',
    'nombre',
    'empresa',
    'cargo',
    'rol',
    'celular',
    'ocupacion',
    'acciones',
  ];
  readonly ocupacionEmpresa = signal<OcupacionEmpresaResumen | null>(null);
  readonly loadingOcupacion = signal(false);
  readonly errorOcupacion = signal<string | null>(null);

  readonly buscarControl = new FormControl('', { nonNullable: true });
  readonly filtrosForm = this.fb.group({
    empresa: new FormControl<string>('', { nonNullable: true }),
    cargo: new FormControl<string>('', { nonNullable: true }),
    rol: new FormControl<string>('', { nonNullable: true }),
    ocupacionMin: new FormControl<number | null>(null),
    ocupacionMax: new FormControl<number | null>(null),
  });
  readonly empresas = signal<string[]>([]);
  readonly cargos = signal<string[]>([]);
  readonly roles = signal<string[]>([]);
  readonly filtrosVigentes = signal<TalentoFiltros>({});
  readonly hayFiltrosActivos = computed(() => Object.keys(this.filtrosVigentes()).length > 0);

  ngOnInit(): void {
    this.configurarFiltros();
    this.configurarPeticiones();
    this.cargarOpcionesFiltros();
    this.loadOcupacionEmpresa();
    this.aplicarFiltros();
  }

  load(pageIndex = this.pageIndex()): void {
    this.enviarPeticion(pageIndex, this.filtrosVigentes(), true);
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
        empresa: '',
        cargo: '',
        rol: '',
        ocupacionMin: null,
        ocupacionMax: null,
      },
      { emitEvent: false },
    );
    if (this.buscarControl.value !== '') {
      this.buscarControl.setValue('');
    }
    this.aplicarFiltros();
  }

  getOcupacionClass(ocupacion: number | string | null | undefined): string {
    if (ocupacion == null || ocupacion === '') {
      return '';
    }
    const valor =
      typeof ocupacion === 'string' ? parseFloat(ocupacion.replace(',', '.')) : Number(ocupacion);
    if (valor === 0 || valor === 100) {
      return 'ocupacion-critica';
    }
    return 'ocupacion-normal';
  }

  loadOcupacionEmpresa(): void {
    this.loadingOcupacion.set(true);
    this.errorOcupacion.set(null);
    this.http.get<OcupacionEmpresaResumen>(`${API_BASE_URL}/api/kpi/ocupacion-empresa`).subscribe({
      next: (data) => {
        this.ocupacionEmpresa.set(data);
        this.loadingOcupacion.set(false);
      },
      error: () => {
        this.errorOcupacion.set('No se pudo cargar la ocupación por empresa.');
        this.loadingOcupacion.set(false);
      },
    });
  }

  openTalento(talento: Talento): void {
    this.router.navigate(['/talento', talento.id]);
  }

  openCreate(): void {
    this.dialog
      .open(TalentoFormDialog, {
        data: { talento: null },
        width: '640px',
        maxWidth: '95vw',
        maxHeight: '90vh',
      })
      .afterClosed()
      .subscribe((saved) => {
        if (saved) {
          this.notify('Talento creado correctamente.');
          this.cargarEmpresas();
          this.load(Math.floor(this.total() / this.pageSize()));
        }
      });
  }

  openEdit(talento: Talento): void {
    this.dialog
      .open(TalentoFormDialog, {
        data: { talento },
        width: '640px',
        maxWidth: '95vw',
        maxHeight: '90vh',
      })
      .afterClosed()
      .subscribe((saved) => {
        if (saved) {
          this.notify('Talento actualizado correctamente.');
          this.cargarEmpresas();
          this.load();
        }
      });
  }

  remove(talento: Talento): void {
    this.dialog
      .open(ConfirmDialog, {
        data: {
          title: 'Eliminar talento',
          message: `¿Seguro que deseas eliminar a "${talento.nombre}" (${talento.usuario})? Esta acción no se puede deshacer.`,
        },
      })
      .afterClosed()
      .subscribe((confirmed) => {
        if (!confirmed) {
          return;
        }
        this.api.delete(talento.id).subscribe({
          next: () => {
            this.notify('Talento eliminado.');
            this.cargarEmpresas();
            this.load();
          },
          error: () => this.notify('No se pudo eliminar el talento.', true),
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

    const { empresa, cargo, rol, ocupacionMin, ocupacionMax } = this.filtrosForm.controls;

    merge(empresa.valueChanges, cargo.valueChanges, rol.valueChanges)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(() => this.aplicarFiltros());

    merge(ocupacionMin.valueChanges, ocupacionMax.valueChanges)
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
          this.api.getTalentosPaginados(page, size, 'id,asc', filtros).pipe(
            map((data) => ({ ok: true as const, data, page })),
            catchError((error: { error?: { message?: string } }) =>
              of({
                ok: false as const,
                page,
                message:
                  error?.error?.message ??
                  'No se pudieron cargar los talentos. Verifica que el backend esté activo.',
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
        if (data.content.length === 0 && total > 0 && resultado.page > 0) {
          this.load(resultado.page - 1);
          return;
        }
        this.talentos.set(data.content);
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

  private enviarPeticion(pageIndex: number, filtros: TalentoFiltros, forzar: boolean): void {
    const clave = JSON.stringify({ pageIndex, size: this.pageSize(), filtros });
    if (!forzar && clave === this.ultimaClave) {
      return;
    }
    this.ultimaClave = clave;
    this.peticiones$.next({ page: pageIndex, size: this.pageSize(), filtros });
  }

  private construirFiltros(): TalentoFiltros {
    const raw = this.filtrosForm.getRawValue();
    const filtros: TalentoFiltros = {};
    const q = this.buscarControl.value.trim();
    if (q) {
      filtros.q = q;
    }
    if (raw.empresa) {
      filtros.empresa = raw.empresa;
    }
    if (raw.cargo) {
      filtros.cargo = raw.cargo;
    }
    if (raw.rol) {
      filtros.rol = raw.rol;
    }
    if (raw.ocupacionMin != null && Number.isFinite(raw.ocupacionMin)) {
      filtros.ocupacionMin = raw.ocupacionMin;
    }
    if (raw.ocupacionMax != null && Number.isFinite(raw.ocupacionMax)) {
      filtros.ocupacionMax = raw.ocupacionMax;
    }
    return filtros;
  }

  private cargarOpcionesFiltros(): void {
    this.cargarEmpresas();
    this.api.getCargos().subscribe({
      next: (cargos) => this.cargos.set(cargos),
      error: () => this.cargos.set([]),
    });
    this.api.getRoles().subscribe({
      next: (roles) => this.roles.set(roles),
      error: () => this.roles.set([]),
    });
  }

  private cargarEmpresas(): void {
    this.api.getEmpresasFiltro().subscribe({
      next: (empresas) => this.empresas.set(empresas),
      error: () => this.empresas.set([]),
    });
  }

  private notify(message: string, isError = false): void {
    this.snack.open(message, 'Cerrar', {
      duration: 3500,
      panelClass: isError ? 'snack-error' : 'snack-success',
    });
  }
}
