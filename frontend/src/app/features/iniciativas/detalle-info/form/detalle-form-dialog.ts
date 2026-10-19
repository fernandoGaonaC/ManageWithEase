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

  readonly form = this.fb.group({
    usuario: this.fb.nonNullable.control('', [Validators.required]),
    porcentaje_participacion: this.fb.nonNullable.control(0, [Validators.min(0)]),
    carga_real: this.fb.nonNullable.control(0, [Validators.min(0)]),
  });

  constructor() {
    const detalle = this.data.detalle;
    if (detalle) {
      this.form.reset({
        usuario: detalle.usuario,
        porcentaje_participacion: detalle.porcentaje_participacion,
        carga_real: detalle.carga_real,
      });
    }
  }

  ngOnInit(): void {
    this.talentoApi.getTalentos().subscribe({
      next: (data) => this.talentos.set(data),
      error: () => this.error.set('No se pudieron cargar los talentos disponibles.'),
    });
  }

  save(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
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
      error: () => {
        this.saving.set(false);
        this.error.set('No se pudo guardar el detalle. Intenta nuevamente.');
      },
    });
  }

  cancel(): void {
    this.ref.close(false);
  }
}
