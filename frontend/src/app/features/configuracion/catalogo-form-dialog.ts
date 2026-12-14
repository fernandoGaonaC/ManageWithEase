import { Component, inject, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatIconModule } from '@angular/material/icon';
import { CatalogoApi } from './catalogo-api';
import { CatalogoOpcion, CatalogoPayload, TipoCatalogo } from './catalogo.model';

export interface CatalogoFormData {
  tipo: TipoCatalogo;
  opcion: CatalogoOpcion | null;
}

const TIPO_LABELS: Record<TipoCatalogo, string> = {
  CARGO: 'Cargo',
  ROL: 'Rol',
  ESTADO_INICIATIVA: 'Estado de iniciativa',
};

const TIPO_ICONOS: Record<TipoCatalogo, string> = {
  CARGO: 'work',
  ROL: 'manage_accounts',
  ESTADO_INICIATIVA: 'flag',
};

@Component({
  selector: 'app-catalogo-form-dialog',
  imports: [
    ReactiveFormsModule,
    MatDialogModule,
    MatFormFieldModule,
    MatInputModule,
    MatIconModule,
  ],
  templateUrl: './catalogo-form-dialog.html',
})
export class CatalogoFormDialog {
  private readonly api = inject(CatalogoApi);
  private readonly fb = inject(FormBuilder);
  private readonly ref = inject(MatDialogRef<CatalogoFormDialog, boolean>);
  readonly data = inject<CatalogoFormData>(MAT_DIALOG_DATA);

  readonly isEdit = this.data.opcion !== null;
  readonly tipoLabel = TIPO_LABELS[this.data.tipo];
  readonly icono = TIPO_ICONOS[this.data.tipo];
  readonly saving = signal(false);
  readonly error = signal<string | null>(null);

  readonly form = this.fb.nonNullable.group({
    valor: ['', [Validators.required, Validators.maxLength(100)]],
  });

  constructor() {
    const opcion = this.data.opcion;
    if (opcion) {
      this.form.reset({ valor: opcion.valor });
    }
  }

  save(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const raw = this.form.getRawValue();
    const payload: CatalogoPayload = {
      tipo: this.data.tipo,
      valor: raw.valor.trim(),
    };

    this.saving.set(true);
    this.error.set(null);
    this.ref.disableClose = true;

    const opcion = this.data.opcion;
    const request = opcion ? this.api.update(opcion.id, payload) : this.api.create(payload);

    request.subscribe({
      next: () => {
        this.saving.set(false);
        this.ref.close(true);
      },
      error: (err: HttpErrorResponse) => {
        this.saving.set(false);
        this.ref.disableClose = false;
        this.error.set(err.error?.message ?? 'No se pudo guardar la opción. Intenta nuevamente.');
      },
    });
  }

  cancel(): void {
    if (!this.saving()) {
      this.ref.close(false);
    }
  }
}
