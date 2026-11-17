import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatIconModule } from '@angular/material/icon';
import { TribuApi } from './tribu-api';
import { Tribu, TribuPayload } from './tribu.model';
import { TalentoApi } from '../talentos/talentos-api';
import { Talento } from '../talentos/talento.model';

export interface TribuFormData {
  tribu: Tribu | null;
}

@Component({
  selector: 'app-tribu-form-dialog',
  imports: [
    ReactiveFormsModule,
    MatDialogModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatIconModule,
  ],
  templateUrl: './tribu-form-dialog.html',
})
export class TribuFormDialog implements OnInit {
  private readonly api = inject(TribuApi);
  private readonly talentoApi = inject(TalentoApi);
  private readonly fb = inject(FormBuilder);
  private readonly ref = inject(MatDialogRef<TribuFormDialog, boolean>);
  readonly data = inject<TribuFormData>(MAT_DIALOG_DATA);

  readonly isEdit = this.data.tribu !== null;
  readonly talentos = signal<Talento[]>([]);
  readonly saving = signal(false);
  readonly error = signal<string | null>(null);

  readonly form = this.fb.group({
    nombre: this.fb.nonNullable.control('', [Validators.required, Validators.maxLength(80)]),
    id_lider: this.fb.control<number | null>(null),
    Codigo: this.fb.nonNullable.control('', [Validators.maxLength(10),Validators.required]),
  });

  constructor() {
    const tribu = this.data.tribu;
    if (tribu) {
      this.form.reset({
        nombre: tribu.nombre,
        id_lider: tribu.id_lider ?? null,
        Codigo: tribu.Codigo ?? '',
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

    const value = this.form.getRawValue();
    const payload: TribuPayload = {
      nombre: value.nombre,
      id_lider: value.id_lider ?? null,
      Codigo: value.Codigo || null,
    };
    const tribu = this.data.tribu;
    this.saving.set(true);
    this.error.set(null);

    const request = tribu ? this.api.update(tribu.id_tribu, payload) : this.api.create(payload);
    request.subscribe({
      next: () => {
        this.saving.set(false);
        this.ref.close(true);
      },
      error: () => {
        this.saving.set(false);
        this.error.set('No se pudo guardar la tribu. Intenta nuevamente.');
      },
    });
  }

  cancel(): void {
    this.ref.close(false);
  }
}
