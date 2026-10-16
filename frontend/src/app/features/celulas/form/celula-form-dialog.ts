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
  private readonly fb = inject(FormBuilder);
  private readonly ref = inject(MatDialogRef<CelulaFormDialog, boolean>);
  readonly data = inject<CelulaFormData>(MAT_DIALOG_DATA);

  readonly isEdit = this.data.celula !== null;
  readonly tribus = signal<Tribu[]>([]);
  readonly saving = signal(false);
  readonly error = signal<string | null>(null);

  readonly form = this.fb.nonNullable.group({
    id_celula: [0, [Validators.required, Validators.min(1)]],
    nombre: ['', [Validators.required, Validators.maxLength(80)]],
    id_tribu: [0, [Validators.required, Validators.min(1)]],
  });

  constructor() {
    const celula = this.data.celula;
    if (celula) {
      this.form.reset({
        id_celula: celula.id_celula,
        nombre: celula.nombre,
        id_tribu: celula.tribu?.id_tribu ?? 0,
      });
      this.form.controls.id_celula.disable();
    }
  }

  ngOnInit(): void {
    this.tribuApi.getTribus().subscribe({
      next: (data) => this.tribus.set(data),
      error: () => this.error.set('No se pudieron cargar las tribus disponibles.'),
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
