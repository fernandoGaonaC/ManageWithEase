import { Component, OnInit, inject, signal } from '@angular/core';
import { MatTableModule } from '@angular/material/table';
import { MatIconModule } from '@angular/material/icon';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatDialog } from '@angular/material/dialog';
import { forkJoin } from 'rxjs';
import { CatalogoApi } from './catalogo-api';
import { CatalogoOpcion, TipoCatalogo } from './catalogo.model';
import { CatalogoFormDialog } from './catalogo-form-dialog';
import { ConfirmDialog } from '../../shared/confirm-dialog/confirm-dialog';

interface SeccionCatalogo {
  tipo: TipoCatalogo;
  titulo: string;
  descripcion: string;
  icono: string;
}

@Component({
  selector: 'app-configuracion-feature',
  imports: [MatTableModule, MatIconModule],
  templateUrl: './configuracion.html',
})
export class ConfiguracionFeature implements OnInit {
  private readonly api = inject(CatalogoApi);
  private readonly snack = inject(MatSnackBar);
  private readonly dialog = inject(MatDialog);

  readonly secciones: SeccionCatalogo[] = [
    {
      tipo: 'CARGO',
      titulo: 'Cargos',
      descripcion: 'Opciones disponibles al registrar o editar un talento.',
      icono: 'work',
    },
    {
      tipo: 'ROL',
      titulo: 'Roles',
      descripcion: 'Roles disponibles para talentos y para integrantes de célula.',
      icono: 'manage_accounts',
    },
    {
      tipo: 'ESTADO_INICIATIVA',
      titulo: 'Estados de iniciativa',
      descripcion: 'Estados disponibles al registrar o editar una iniciativa.',
      icono: 'flag',
    },
  ];

  readonly opciones = signal<Record<TipoCatalogo, CatalogoOpcion[]>>({
    CARGO: [],
    ROL: [],
    ESTADO_INICIATIVA: [],
  });
  readonly loading = signal(false);
  readonly error = signal<string | null>(null);
  readonly columns = ['orden', 'valor', 'acciones'];

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.error.set(null);
    forkJoin({
      CARGO: this.api.listar('CARGO'),
      ROL: this.api.listar('ROL'),
      ESTADO_INICIATIVA: this.api.listar('ESTADO_INICIATIVA'),
    }).subscribe({
      next: (data) => {
        this.opciones.set(data);
        this.loading.set(false);
      },
      error: () => {
        this.error.set('No se pudieron cargar los catálogos. Verifica que el backend esté activo.');
        this.loading.set(false);
      },
    });
  }

  opcionesDe(tipo: TipoCatalogo): CatalogoOpcion[] {
    return this.opciones()[tipo];
  }

  openCreate(tipo: TipoCatalogo): void {
    this.dialog
      .open(CatalogoFormDialog, {
        data: { tipo, opcion: null },
        width: '480px',
        maxWidth: '95vw',
        maxHeight: '90vh',
      })
      .afterClosed()
      .subscribe((saved) => {
        if (saved) {
          this.notify('Opción creada correctamente.');
          this.load();
        }
      });
  }

  openEdit(opcion: CatalogoOpcion): void {
    this.dialog
      .open(CatalogoFormDialog, {
        data: { tipo: opcion.tipo, opcion },
        width: '480px',
        maxWidth: '95vw',
        maxHeight: '90vh',
      })
      .afterClosed()
      .subscribe((saved) => {
        if (saved) {
          this.notify('Opción actualizada correctamente.');
          this.load();
        }
      });
  }

  remove(opcion: CatalogoOpcion): void {
    this.dialog
      .open(ConfirmDialog, {
        data: {
          title: 'Eliminar opción',
          message: `¿Seguro que deseas eliminar "${opcion.valor}" del catálogo?`,
        },
      })
      .afterClosed()
      .subscribe((confirmed) => {
        if (!confirmed) {
          return;
        }
        this.api.delete(opcion.id).subscribe({
          next: () => {
            this.notify('Opción eliminada.');
            this.load();
          },
          error: () => this.notify('No se pudo eliminar la opción.', true),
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
