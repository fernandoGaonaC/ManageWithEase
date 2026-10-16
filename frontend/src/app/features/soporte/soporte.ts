import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { MatTableModule } from '@angular/material/table';
import { MatIconModule } from '@angular/material/icon';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatDialog } from '@angular/material/dialog';
import { SoporteApi } from './soporte-api';
import { Soporte } from './soporte.model';
import { SoporteFormDialog } from './soporte-form-dialog';
import { ConfirmDialog } from '../../shared/confirm-dialog/confirm-dialog';
import { FullCalendarModule, CalendarOptions, EventInput } from '@fullcalendar/angular';
import themePlugin from '@fullcalendar/angular/themes/monarch';
import dayGridPlugin from '@fullcalendar/angular/daygrid';
import esLocale from 'fullcalendar/locales/es';
@Component({
  selector: 'app-soporte-feature',
  imports: [MatTableModule, MatIconModule, FullCalendarModule],
  templateUrl: './soporte.html',
  styleUrl: './soporte.css',
})
export class SoporteFeature implements OnInit {
  private readonly api = inject(SoporteApi);
  private readonly snack = inject(MatSnackBar);
  private readonly dialog = inject(MatDialog);

  readonly soportes = signal<Soporte[]>([]);
  readonly loading = signal(false);
  readonly error = signal<string | null>(null);
  readonly columnas = ['id_soporte', 'talento', 'fecha_inicio', 'fecha_fin', 'acciones'];

  readonly eventos = computed<EventInput[]>(() =>
    this.soportes().map((soporte) => ({
      title: soporte.talento
        ? `${soporte.talento.nombre} (${soporte.talento.empresa})`
        : `Soporte #${soporte.id_soporte}`,
      start: soporte.fecha_inicio,
      end: siguienteDia(soporte.fecha_fin),
      allDay: true,
    })),
  );

  calendarOptions: CalendarOptions = {
    plugins: [themePlugin, dayGridPlugin],
    initialView: 'dayGridMonth',
    locale: esLocale,
    weekends: true,
    headerToolbar: {
      left: 'prev,next today',
      center: 'title',
      right: 'dayGridMonth,dayGridWeek',
    },
  };

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.error.set(null);
    this.api.getSoportes().subscribe({
      next: (data) => {
        this.soportes.set(data);
        this.loading.set(false);
      },
      error: () => {
        this.error.set('No se pudieron cargar los soportes. Verifica que el backend esté activo.');
        this.loading.set(false);
      },
    });
  }

  openCreate(): void {
    this.dialog
      .open(SoporteFormDialog, { data: { soporte: null }, width: '640px', maxWidth: '95vw', maxHeight: '90vh' })
      .afterClosed()
      .subscribe((saved) => {
        if (saved) {
          this.notify('Soporte creado correctamente.');
          this.load();
        }
      });
  }

  openEdit(soporte: Soporte): void {
    this.dialog
      .open(SoporteFormDialog, { data: { soporte }, width: '640px', maxWidth: '95vw', maxHeight: '90vh' })
      .afterClosed()
      .subscribe((saved) => {
        if (saved) {
          this.notify('Soporte actualizado correctamente.');
          this.load();
        }
      });
  }

  remove(soporte: Soporte): void {
    this.dialog
      .open(ConfirmDialog, {
        data: {
          title: 'Eliminar soporte',
          message: `¿Seguro que deseas eliminar el soporte #${soporte.id_soporte}? Esta acción no se puede deshacer.`,
        },
      })
      .afterClosed()
      .subscribe((confirmed) => {
        if (!confirmed) {
          return;
        }
        this.api.delete(soporte.id_soporte).subscribe({
          next: () => {
            this.notify('Soporte eliminado.');
            this.load();
          },
          error: () => this.notify('No se pudo eliminar el soporte.', true),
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

function siguienteDia(fecha: string): string {
  const [year, month, day] = fecha.split('-').map(Number);
  const date = new Date(year, month - 1, day + 1);
  const mm = String(date.getMonth() + 1).padStart(2, '0');
  const dd = String(date.getDate()).padStart(2, '0');
  return `${date.getFullYear()}-${mm}-${dd}`;
}
