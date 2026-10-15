import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatIconModule } from '@angular/material/icon';
import { TribuApi } from './tribu-api';
import { Tribu } from './tribu.model';

export interface TribuFormData {
  tribu: Tribu | null;
}

@Component({
  selector: 'app-tribu-form-dialog',
  imports: [ReactiveFormsModule, MatDialogModule, MatFormFieldModule, MatInputModule, MatIconModule],
  templateUrl: './tribu-form-dialog.html',
})
export class TribuFormDialog {
  private readonly api = inject(TribuApi);
  private readonly fb = inject(FormBuilder);
  private readonly ref = inject(MatDialogRef<TribuFormDialog, boolean>);
  readonly data = inject<TribuFormData>(MAT_DIALOG_DATA);

  readonly isEdit = this.data.tribu !== null;
  readonly saving = signal(false);
  readonly error = signal<string | null>(null);

  readonly form = this.fb.nonNullable.group({
    id_tribu: [0, [Validators.required, Validators.min(1)]],
    nombre: ['', [Validators.required, Validators.maxLength(80)]],
  });

  constructor() {
    const tribu = this.data.tribu;
    if (tribu) {
      this.form.reset({ id_tribu: tribu.id_tribu, nombre: tribu.nombre });
      this.form.controls.id_tribu.disable();
    }
  }

  save(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const value = this.form.getRawValue();
    const tribu = this.data.tribu;
    this.saving.set(true);
    this.error.set(null);

    const request = tribu ? this.api.update(tribu.id_tribu, value) : this.api.create(value);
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
