import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatIconModule } from '@angular/material/icon';
import { CelulaApi } from '../celula-api';
import { Celula, CelulaPayload } from '../celula.model';
import { TribuApi } from '../../tribus/tribu-api';
import { Tribu } from '../../tribus/tribu.model';
import { TalentoApi } from '../../talentos/talentos-api';
import { Talento } from '../../talentos/talento.model';

export interface CelulaFormData {
  celula: Celula | null;
}

@Component({
  selector: 'app-celula-form-dialog',
  imports: [
    ReactiveFormsModule,
    MatDialogModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatIconModule,
  ],
  templateUrl: './celula-form-dialog.html',
})
export class CelulaFormDialog implements OnInit {
  private readonly api = inject(CelulaApi);
  private readonly tribuApi = inject(TribuApi);
  private readonly talentoApi = inject(TalentoApi);
  private readonly fb = inject(FormBuilder);
  private readonly ref = inject(MatDialogRef<CelulaFormDialog, boolean>);
  readonly data = inject<CelulaFormData>(MAT_DIALOG_DATA);

  readonly isEdit = this.data.celula !== null;
  readonly tribus = signal<Tribu[]>([]);
  readonly talentos = signal<Talento[]>([]);
  readonly saving = signal(false);
  readonly error = signal<string | null>(null);

  readonly form = this.fb.nonNullable.group({
    nombre: ['', [Validators.required, Validators.maxLength(80)]],
    id_lider: [0, [Validators.required, Validators.min(1)]],
    id_tribu: [0, [Validators.required, Validators.min(1)]],
    talento_requerido: [0, [Validators.required, Validators.min(0)]],
  });

  constructor() {
    const celula = this.data.celula;
    if (celula) {
      this.form.reset({
        nombre: celula.nombre,
        id_lider: celula.id_lider ?? 0,
        id_tribu: celula.id_tribu,
        talento_requerido: celula.talento_requerido,
      });
    }
  }

  ngOnInit(): void {
    this.tribuApi.getTribus().subscribe({
      next: (data) => this.tribus.set(data),
      error: () => this.error.set('No se pudieron cargar las tribus disponibles.'),
    });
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

    const value: CelulaPayload = this.form.getRawValue();
    const celula = this.data.celula;
    this.saving.set(true);
    this.error.set(null);

    const request = celula ? this.api.update(celula.id_celula, value) : this.api.create(value);
    request.subscribe({
      next: () => {
        this.saving.set(false);
        this.ref.close(true);
      },
      error: () => {
        this.saving.set(false);
        this.error.set('No se pudo guardar la célula. Intenta nuevamente.');
      },
    });
  }

  cancel(): void {
    this.ref.close(false);
  }
}
