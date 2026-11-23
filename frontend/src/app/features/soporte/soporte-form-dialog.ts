import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatIconModule } from '@angular/material/icon';
import { SoporteApi } from './soporte-api';
import { Soporte, SoportePayload } from './soporte.model';
import { TalentoApi } from '../talentos/talentos-api';
import { Talento } from '../talentos/talento.model';

export interface SoporteFormData {
  soporte: Soporte | null;
}

@Component({
  selector: 'app-soporte-form-dialog',
  imports: [
    ReactiveFormsModule,
    MatDialogModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatDatepickerModule,
    MatIconModule,
  ],
  templateUrl: './soporte-form-dialog.html',
})
export class SoporteFormDialog implements OnInit {
  private readonly api = inject(SoporteApi);
  private readonly talentoApi = inject(TalentoApi);
  private readonly fb = inject(FormBuilder);
  private readonly ref = inject(MatDialogRef<SoporteFormDialog, boolean>);
  readonly data = inject<SoporteFormData>(MAT_DIALOG_DATA);

  readonly isEdit = this.data.soporte !== null;
  readonly talentos = signal<Talento[]>([]);
  readonly soportes = signal<Soporte[]>([]);
  readonly saving = signal(false);
  readonly error = signal<string | null>(null);
  readonly hoy = new Date(new Date().setHours(0, 0, 0, 0));

  readonly form = this.fb.group({
    id_talento: this.fb.nonNullable.control(0, [Validators.required, Validators.min(1)]),
    fecha_inicio: this.fb.control<Date | null>(null, [Validators.required]),
    fecha_fin: this.fb.control<Date | null>(null, [Validators.required]),
  });
  get minFechaFin(): Date {
    return this.form.controls.fecha_inicio.value ?? this.hoy;
  }
  constructor() {
    const soporte = this.data.soporte;
    if (soporte) {
      this.form.reset({
        id_talento: soporte.id_talento,
        fecha_inicio: this.parseDate(soporte.fecha_inicio),
        fecha_fin: this.parseDate(soporte.fecha_fin),
      });
    }
  }
  ngOnInit(): void {
    this.talentoApi.getTalentos().subscribe({
      next: (data) => this.talentos.set(data),
      error: () => this.error.set('No se pudieron cargar los talentos disponibles.'),
    });
    this.api.getSoportes().subscribe({
      next: (data) => this.soportes.set(data),
      error: () => this.soportes.set([]),
    });
  }

  save(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const value = this.form.getRawValue();
    if (value.fecha_inicio && value.fecha_fin) {
      if (this.haySolapamiento(value.id_talento, value.fecha_inicio, value.fecha_fin)) {
        this.error.set(
          'El talento ya tiene un soporte asignado en ese rango de fechas. ' +
            'Selecciona fechas posteriores a la culminación del soporte existente.',
        );
        return;
      }
    }

    const payload: SoportePayload = {
      ...value,
      fecha_inicio: this.formatDate(value.fecha_inicio),
      fecha_fin: this.formatDate(value.fecha_fin),
    };
    const soporte = this.data.soporte;
    this.saving.set(true);
    this.error.set(null);

    const request = soporte
      ? this.api.update(soporte.id_soporte, payload)
      : this.api.create(payload);
    request.subscribe({
      next: () => {
        this.saving.set(false);
        this.ref.close(true);
      },
      error: (err: HttpErrorResponse) => {
        this.saving.set(false);
        this.error.set(
          err.error?.message ??
            err.error?.detalles ??
            'No se pudo guardar el soporte. Intenta nuevamente.',
        );
      },
    });
  }

  cancel(): void {
    this.ref.close(false);
  }

  private haySolapamiento(idTalento: number, inicio: Date, fin: Date): boolean {
    const idActual = this.data.soporte?.id_soporte;
    const inicioNuevo = inicio.getTime();
    const finNuevo = fin.getTime();

    return this.soportes().some((soporte) => {
      if (soporte.id_talento !== idTalento || soporte.id_soporte === idActual) {
        return false;
      }

      const inicioExistente = this.parseDate(soporte.fecha_inicio);
      const finExistente = this.parseDate(soporte.fecha_fin);
      if (!inicioExistente || !finExistente) {
        return false;
      }

      return inicioNuevo <= finExistente.getTime() && finNuevo >= inicioExistente.getTime();
    });
  }

  private parseDate(value?: string | null): Date | null {
    if (!value) {
      return null;
    }
    const [year, month, day] = value.slice(0, 10).split('-').map(Number);
    return new Date(year, month - 1, day);
  }

  /** Convierte el Date del datepicker a `YYYY-MM-DD` para el backend. */
  private formatDate(value: Date | null): string | null {
    if (!value) {
      return null;
    }
    const month = String(value.getMonth() + 1).padStart(2, '0');
    const day = String(value.getDate()).padStart(2, '0');
    return `${value.getFullYear()}-${month}-${day}`;
  }
}
