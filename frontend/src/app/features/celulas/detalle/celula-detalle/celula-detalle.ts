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
import { CelulaApi } from '../../celula-api';
import { Celula } from '../../celula.model';
import { CelulaEstrategaApi } from '../celula-estratega-api';
import { CelulaEstratega } from '../celula-estratega.model';
import { CelulaEstrategaFormDialog } from '../form/celula-estratega-form-dialog';

@Component({
  selector: 'app-celula-detalle',
  imports: [MatTableModule, MatIconModule],
  styleUrl: './celula-detalle.css',
  templateUrl: './celula-detalle.html',
})
export class CelulaDetalle implements OnInit {
  private readonly api = inject(TalentoCelulaApi);
  private readonly estrategaApi = inject(CelulaEstrategaApi);
  private readonly talentoApi = inject(TalentoApi);
  private readonly celulaApi = inject(CelulaApi);
  private readonly snack = inject(MatSnackBar);
  private readonly dialog = inject(MatDialog);

  readonly idCelula = input.required<number>();

  readonly talentosCelula = signal<TalentoCelula[]>([]);
  readonly estrategas = signal<CelulaEstratega[]>([]);
  readonly talentos = signal<Talento[]>([]);
  readonly celula = signal<Celula | null>(null);
  readonly loading = signal(false);
  readonly loadingEstrategas = signal(false);
  readonly error = signal<string | null>(null);
  readonly errorEstrategas = signal<string | null>(null);
  readonly columnas = ['talento', 'rol_celula', 'acciones'];
  readonly columnasEstrategas = ['estratega', 'acciones'];

  readonly talentoRequerido = computed(() => this.celula()?.talento_requerido ?? null);

  readonly puedeAgregar = computed(() => {
    const requerido = this.talentoRequerido();
    return requerido == null || this.talentosCelula().length < requerido;
  });

  private readonly talentosPorId = computed(
    () => new Map(this.talentos().map((talento) => [talento.id, talento])),
  );

  constructor() {
    effect(() => {
      const id = this.idCelula();
      this.loadCelula(id);
      this.load(id);
      this.loadEstrategas(id);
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

  estrategaNombre(estratega: CelulaEstratega): string {
    return (
      this.talentosPorId().get(estratega.id_estratega)?.nombre ??
      `Talento #${estratega.id_estratega}`
    );
  }

  estrategaUsuario(estratega: CelulaEstratega): string {
    return this.talentosPorId().get(estratega.id_estratega)?.usuario ?? '';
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

  loadEstrategas(idCelula: number = this.idCelula()): void {
    this.loadingEstrategas.set(true);
    this.errorEstrategas.set(null);
    this.estrategaApi.getAll().subscribe({
      next: (data) => {
        this.estrategas.set(data.filter((estratega) => estratega.id_celula === idCelula));
        this.loadingEstrategas.set(false);
      },
      error: () => {
        this.errorEstrategas.set(
          'No se pudieron cargar los estrategas. Verifica que el backend esté activo.',
        );
        this.loadingEstrategas.set(false);
      },
    });
  }

  private loadCelula(idCelula: number): void {
    this.celulaApi.getCelula(idCelula).subscribe({
      next: (data) => this.celula.set(data),
      error: () => this.celula.set(null),
    });
  }

  openCreateEstratega(): void {
    this.dialog
      .open(CelulaEstrategaFormDialog, {
        data: { estratega: null, idCelula: this.idCelula() },
        width: '560px',
        maxWidth: '95vw',
        maxHeight: '90vh',
      })
      .afterClosed()
      .subscribe((saved) => {
        if (saved) {
          this.notify('Estratega añadido correctamente.');
          this.loadEstrategas();
        }
      });
  }

  openEditEstratega(estratega: CelulaEstratega): void {
    this.dialog
      .open(CelulaEstrategaFormDialog, {
        data: { estratega, idCelula: this.idCelula() },
        width: '560px',
        maxWidth: '95vw',
        maxHeight: '90vh',
      })
      .afterClosed()
      .subscribe((saved) => {
        if (saved) {
          this.notify('Estratega actualizado correctamente.');
          this.loadEstrategas();
        }
      });
  }

  removeEstratega(estratega: CelulaEstratega): void {
    this.dialog
      .open(ConfirmDialog, {
        data: {
          title: 'Eliminar estratega',
          message: `¿Seguro que deseas eliminar a "${this.estrategaNombre(estratega)}" como estratega de esta célula?`,
        },
      })
      .afterClosed()
      .subscribe((confirmed) => {
        if (!confirmed) {
          return;
        }
        this.estrategaApi.delete(estratega.id).subscribe({
          next: () => {
            this.notify('Estratega eliminado.');
            this.loadEstrategas();
          },
          error: () => this.notify('No se pudo eliminar el estratega.', true),
        });
      });
  }

  openCreate(): void {
    if (!this.puedeAgregar()) {
      this.notify('La célula ya alcanzó la cantidad de talentos requeridos.', true);
      return;
    }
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
