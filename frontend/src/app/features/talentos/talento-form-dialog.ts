import { Component, OnInit,inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatIconModule } from '@angular/material/icon';
import { TalentoApi } from './talentos-api';
import { Talento } from './talento.model';
import { MatSelectModule } from '@angular/material/select';

export interface TalentoFormData {
  talento: Talento | null;
}

@Component({
  selector: 'app-talento-form-dialog',
  imports: [
    ReactiveFormsModule,
    MatDialogModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatIconModule,
  ],
  templateUrl: './talento-form-dialog.html',
})
export class TalentoFormDialog {
  private readonly api = inject(TalentoApi);
  private readonly fb = inject(FormBuilder);
  private readonly ref = inject(MatDialogRef<TalentoFormDialog, boolean>);
  readonly data = inject<TalentoFormData>(MAT_DIALOG_DATA);

  readonly roles=signal<string[]>([]);
  readonly cargos=signal<string[]>([]);
  
  readonly isEdit = this.data.talento !== null;
  readonly saving = signal(false);
  readonly error = signal<string | null>(null);

  // Asegúrate de que estas longitudes coincidan con tu HTML
  readonly form = this.fb.nonNullable.group({
    usuario: ['', [Validators.required, Validators.maxLength(8), Validators.required]],
    nombre: ['', [Validators.required, Validators.maxLength(80),Validators.required]],
    empresa: ['', [Validators.required, Validators.maxLength(80),Validators.required]],
    celular: ['', [Validators.maxLength(10),Validators.required]],
    cargo: ['', [Validators.maxLength(80), Validators.required]],
    rol: ['', [Validators.maxLength(80), Validators.required]],
  });

  constructor() {
    const talento = this.data.talento;
    if (talento) {
      this.form.reset({
        usuario: talento.usuario,
        nombre: talento.nombre,
        empresa: talento.empresa ?? '',
        celular: talento.celular ?? '',
        cargo: talento.cargo ?? '',
        rol: talento.rol ?? '',
      });
      this.form.controls.usuario.disable();
    }
  }
  ngOnInit(): void {
    this.api.getRoles().subscribe({
      next: (data) => this.roles.set(data),
      error: () => this.error.set('No se pudieron cargar los roles disponibles.'),
    });
    this.api.getCargos().subscribe({
      next: (data) => this.cargos.set(data),
      error: () => this.error.set('No se pudieron cargar los cargos disponibles.'),
    });
  }

  save(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const raw = this.form.getRawValue();
    const payload = {
      usuario: raw.usuario.trim(),
      nombre: raw.nombre.trim(),
      empresa: raw.empresa.trim(),
      celular: raw.celular.trim(),
      cargo: raw.cargo.trim(),
      rol: raw.rol.trim(),
    };

    const talento = this.data.talento;
    this.saving.set(true);
    this.error.set(null);
    this.ref.disableClose = true;

    const request = talento ? this.api.update(talento.id, payload) : this.api.create(payload);
    request.subscribe({
      next: () => {
        this.saving.set(false);
        this.ref.close(true);
      },
      error: () => {
        this.saving.set(false);
        this.ref.disableClose = false;
        this.error.set('No se pudo guardar el talento. Intenta nuevamente.');
      },
    });
  }

  cancel(): void {
    if (!this.saving()) {
      this.ref.close(false);
    }
  }
}
