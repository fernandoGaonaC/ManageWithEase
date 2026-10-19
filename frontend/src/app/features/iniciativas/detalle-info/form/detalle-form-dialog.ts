import { DecimalPipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatIconModule } from '@angular/material/icon';
import { DetalleApi } from '../detalle-api';
import { Detalle, DetallePayload } from '../detalle.model';
import { TalentoApi } from '../../../talentos/talentos-api';
import { Talento } from '../../../talentos/talento.model';

export interface DetalleFormData {
  detalle: Detalle | null;
  idIniciativa: number;
}

@Component({
  selector: 'app-detalle-form-dialog',
  imports: [
    DecimalPipe,
    ReactiveFormsModule,
    MatDialogModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatIconModule,
  ],
  templateUrl: './detalle-form-dialog.html',
})
export class DetalleFormDialog implements OnInit {
  private readonly api = inject(DetalleApi);
  private readonly talentoApi = inject(TalentoApi);
  private readonly fb = inject(FormBuilder);
  private readonly ref = inject(MatDialogRef<DetalleFormDialog, boolean>);
  readonly data = inject<DetalleFormData>(MAT_DIALOG_DATA);

  readonly isEdit = this.data.detalle !== null;
  readonly talentos = signal<Talento[]>([]);
  readonly saving = signal(false);
  readonly error = signal<string | null>(null);
  readonly disponible = signal<number | null>(null);
  readonly asignadoPrevio = signal(0);

  readonly form = this.fb.group({
    usuario: this.fb.nonNullable.control('', [Validators.required]),
    porcentaje_participacion: this.fb.nonNullable.control(0, [Validators.min(0)]),
  });

  constructor() {
    const detalle = this.data.detalle;
    if (detalle) {
      this.form.reset({
        usuario: detalle.usuario,
        porcentaje_participacion: detalle.porcentaje_participacion,
      });
    }
  }

  ngOnInit(): void {
    this.talentoApi.getTalentos().subscribe({
      next: (data) => this.talentos.set(data),
      error: () => this.error.set('No se pudieron cargar los talentos disponibles.'),
    });

    this.form.controls.usuario.valueChanges.subscribe((usuario) =>
      this.actualizarDisponibilidad(usuario),
    );
    this.actualizarDisponibilidad(this.form.controls.usuario.value);
  }

  private actualizarDisponibilidad(usuario: string): void {
    const control = this.form.controls.porcentaje_participacion;

    if (!usuario) {
      this.disponible.set(null);
      this.asignadoPrevio.set(0);
      control.setValidators([Validators.min(0)]);
      control.updateValueAndValidity();
      return;
    }

    const propioId = this.data.detalle?.id;
    this.api.getDetallesPorTalento(usuario).subscribe({
      next: (detalles) => {
        if (this.form.controls.usuario.value !== usuario) {
          return;
        }

        const asignado = detalles
          .filter((detalle) => detalle.id !== propioId)
          .reduce((total, detalle) => total + detalle.porcentaje_participacion, 0);
        const restante = Math.max(0, 100 - asignado);

        this.asignadoPrevio.set(asignado);
        this.disponible.set(restante);
        control.setValidators([Validators.min(0), Validators.max(restante)]);
        control.updateValueAndValidity({ emitEvent: false });
      },
      error: () => {
        this.disponible.set(null);
        this.asignadoPrevio.set(0);
        control.setValidators([Validators.min(0)]);
        control.updateValueAndValidity({ emitEvent: false });
      },
    });
  }

  save(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const disponible = this.disponible();
    const porcentaje = this.form.controls.porcentaje_participacion.value;
    if (disponible !== null && porcentaje > disponible) {
      this.error.set(
        `La participación supera el ${disponible}% disponible. El talento ya tiene ${this.asignadoPrevio()}% asignado.`,
      );
      return;
    }

    const payload: DetallePayload = {
      id_planview: this.data.idIniciativa,
      ...this.form.getRawValue(),
    };

    const detalle = this.data.detalle;
    this.saving.set(true);
    this.error.set(null);

    const request = detalle ? this.api.update(detalle.id, payload) : this.api.create(payload);
    request.subscribe({
      next: () => {
        this.saving.set(false);
        this.ref.close(true);
      },
      error: (err: HttpErrorResponse) => {
        this.saving.set(false);
        this.error.set(err.error?.message ?? 'No se pudo guardar el detalle. Intenta nuevamente.');
      },
    });
  }

  cancel(): void {
    this.ref.close(false);
  }
}
