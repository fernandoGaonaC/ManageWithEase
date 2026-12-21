import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { MatTableModule } from '@angular/material/table';
import { MatIconModule } from '@angular/material/icon';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatDialog } from '@angular/material/dialog';
import { SoporteApi } from './soporte-api';
import { Soporte } from './soporte.model';
import { SoporteFormDialog } from './soporte-form-dialog';
import { SoporteEventAction, SoporteEventData, SoporteEventDialog } from './soporte-event-dialog';
import { ConfirmDialog } from '../../shared/confirm-dialog/confirm-dialog';
import { TalentoApi } from '../talentos/talentos-api';
import { Talento } from '../talentos/talento.model';
import {
  FullCalendarModule,
  CalendarOptions,
  EventClickInfo,
  EventInput,
} from '@fullcalendar/angular';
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
  private readonly talentoApi = inject(TalentoApi);
  private readonly snack = inject(MatSnackBar);
  private readonly dialog = inject(MatDialog);

  readonly soportes = signal<Soporte[]>([]);
  readonly talentos = signal<Talento[]>([]);
  readonly loading = signal(false);
  readonly error = signal<string | null>(null);
  readonly columnas = ['id_soporte', 'talento', 'fecha_inicio', 'fecha_fin', 'acciones'];

  private readonly talentosPorId = computed(
    () => new Map(this.talentos().map((talento) => [talento.id, talento])),
  );

  readonly eventos = computed<EventInput[]>(() =>
    this.soportes()
      .filter((soporte): soporte is Soporte & { fecha_inicio: string; fecha_fin: string } =>
        Boolean(soporte.fecha_inicio && soporte.fecha_fin),
      )
      .map((soporte) => {
        const talento = this.talentosPorId().get(soporte.id_talento);
        return {
          id: String(soporte.id_soporte),
          title: talento
            ? `${talento.nombre} (${talento.empresa})`
            : `Soporte #${soporte.id_soporte}`,
          start: soporte.fecha_inicio,
          end: siguienteDia(soporte.fecha_fin),
          allDay: true,
          extendedProps: { soporte },
        };
      }),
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
    eventColor: 'var(--color-accent)',
    eventContrastColor: 'var(--color-on-accent)',
    eventClass: 'soporte-evento',
    eventClick: (info) => this.openEvent(info),
  };

  ngOnInit(): void {
    this.load();
    this.talentoApi.getTalentos().subscribe({
      next: (data) => this.talentos.set(data),
    });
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

  openEvent(info: EventClickInfo): void {
    const soporte = info.event.extendedProps['soporte'] as Soporte | undefined;
    if (!soporte) {
      return;
    }

    this.dialog
      .open<SoporteEventDialog, SoporteEventData, SoporteEventAction | null>(SoporteEventDialog, {
        data: { soporte, talento: this.talentosPorId().get(soporte.id_talento) ?? null },
        width: '460px',
        maxWidth: '95vw',
      })
      .afterClosed()
      .subscribe((action) => {
        if (action === 'edit') {
          this.openEdit(soporte);
        } else if (action === 'delete') {
          this.remove(soporte);
        }
      });
  }

  openCreate(): void {
    this.dialog
      .open(SoporteFormDialog, {
        data: { soporte: null },
        width: '640px',
        maxWidth: '95vw',
        maxHeight: '90vh',
      })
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
      .open(SoporteFormDialog, {
        data: { soporte },
        width: '640px',
        maxWidth: '95vw',
        maxHeight: '90vh',
      })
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
        width: '640px',
        maxWidth: '95vw',
        maxHeight: '90vh',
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
