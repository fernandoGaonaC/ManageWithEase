import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatIconModule } from '@angular/material/icon';
import { TalentoApi } from './talentos-api';
import { Talento } from './talento.model';

export interface TalentoFormData {
  talento: Talento | null;
}

@Component({
  selector: 'app-talento-form-dialog',
  imports: [ReactiveFormsModule, MatDialogModule, MatFormFieldModule, MatInputModule, MatIconModule],
  templateUrl: './talento-form-dialog.html',
})
export class TalentoFormDialog {
  private readonly api = inject(TalentoApi);
  private readonly fb = inject(FormBuilder);
  private readonly ref = inject(MatDialogRef<TalentoFormDialog, boolean>);
  readonly data = inject<TalentoFormData>(MAT_DIALOG_DATA);

  readonly isEdit = this.data.talento !== null;
  readonly saving = signal(false);
  readonly error = signal<string | null>(null);

  readonly form = this.fb.nonNullable.group({
    usuario: ['', [Validators.required, Validators.maxLength(40)]],
    nombre: ['', [Validators.required, Validators.maxLength(80)]],
    empresa: ['', [Validators.required, Validators.maxLength(80)]],
    canal: ['', Validators.maxLength(80)],
    celular: ['', Validators.maxLength(30)],
    ocupacion: this.fb.control<number | null>(null, [Validators.min(0)]),
  });

  constructor() {
    const talento = this.data.talento;
    if (talento) {
      this.form.reset({
        usuario: talento.usuario,
        nombre: talento.nombre,
        empresa: talento.empresa,
        canal: talento.canal,
        celular: talento.celular,
        ocupacion: talento.ocupacion ?? null,
      });
      this.form.controls.usuario.disable();
    }
  }

  save(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const value = this.form.getRawValue();
    const talento = this.data.talento;
    this.saving.set(true);
    this.error.set(null);

    const request = talento ? this.api.update(talento.usuario, value) : this.api.create(value);
    request.subscribe({
      next: () => {
        this.saving.set(false);
        this.ref.close(true);
      },
      error: () => {
        this.saving.set(false);
        this.error.set('No se pudo guardar el talento. Intenta nuevamente.');
      },
    });
  }

  cancel(): void {
    this.ref.close(false);
  }
}
