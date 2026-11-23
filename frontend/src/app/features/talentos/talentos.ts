import { Component, OnInit, inject, signal } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import { MatTableModule } from '@angular/material/table';
import { MatIconModule } from '@angular/material/icon';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatDialog } from '@angular/material/dialog';
import { TalentoApi } from './talentos-api';
import { Talento } from './talento.model';
import { TalentoFormDialog } from './talento-form-dialog';
import { ConfirmDialog } from '../../shared/confirm-dialog/confirm-dialog';
import { Router } from '@angular/router';
@Component({
  selector: 'app-talentos-feature',
  imports: [DecimalPipe, MatTableModule, MatIconModule],
  templateUrl: './talentos.html',
  styleUrl: './talentos.css',
})
export class TalentosFeature implements OnInit {
  private readonly api = inject(TalentoApi);
  private readonly snack = inject(MatSnackBar);
  private readonly dialog = inject(MatDialog);
  private readonly router = inject(Router);
  readonly talentos = signal<Talento[]>([]);
  readonly loading = signal(false);
  readonly error = signal<string | null>(null);
  readonly columns = ['usuario', 'nombre', 'empresa', 'cargo', 'rol', 'celular', 'ocupacion', 'acciones'];

  ngOnInit(): void {
    this.load();
  }

    getOcupacionClass(ocupacion: number | string | null | undefined): string {
    if (ocupacion == null || ocupacion === '') {
      return '';
    }
    
    // Convierte a número de forma segura (soporta decimales con punto o coma)
    const valor = typeof ocupacion === 'string' 
      ? parseFloat(ocupacion.replace(',', '.')) 
      : Number(ocupacion);

    if (valor === 0 || valor === 100) {
      return 'ocupacion-critica'; // Rojo
    }
    
    return 'ocupacion-normal'; // Azul
  }

  load(): void {
    this.loading.set(true);
    this.error.set(null);
    this.api.getTalentos().subscribe({
      next: (data) => {
        this.talentos.set(data);
        this.loading.set(false);
      },
      error: () => {
        this.error.set('No se pudieron cargar los talentos. Verifica que el backend esté activo.');
        this.loading.set(false);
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
          this.load();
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
            this.load();
          },
          error: () => this.notify('No se pudo eliminar el talento.', true),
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
