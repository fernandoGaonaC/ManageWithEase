import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatIconModule } from '@angular/material/icon';
import { CelulaEstrategaApi } from '../celula-estratega-api';
import { CelulaEstratega, CelulaEstrategaPayload } from '../celula-estratega.model';
import { TalentoApi } from '../../../talentos/talentos-api';
import { Talento } from '../../../talentos/talento.model';

export interface CelulaEstrategaFormData {
  estratega: CelulaEstratega | null;
  idCelula: number;
}

@Component({
  selector: 'app-celula-estratega-form-dialog',
  imports: [
    ReactiveFormsModule,
    MatDialogModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatIconModule,
  ],
  templateUrl: './celula-estratega-form-dialog.html',
})
export class CelulaEstrategaFormDialog implements OnInit {
  private readonly api = inject(CelulaEstrategaApi);
  private readonly talentoApi = inject(TalentoApi);
  private readonly fb = inject(FormBuilder);
  private readonly ref = inject(MatDialogRef<CelulaEstrategaFormDialog, boolean>);

  readonly data = inject<CelulaEstrategaFormData>(MAT_DIALOG_DATA);

  readonly isEdit = this.data.estratega !== null;
  readonly talentos = signal<Talento[]>([]);
  readonly talentosOcupados = signal<Set<number>>(new Set());
  readonly saving = signal(false);
  readonly error = signal<string | null>(null);

  readonly form = this.fb.group({
    id_estratega: this.fb.nonNullable.control(0, [Validators.required, Validators.min(1)]),
  });

  constructor() {
    const estratega = this.data.estratega;
    if (estratega) {
      this.form.reset({ id_estratega: estratega.id_estratega });
    }
  }

  ngOnInit(): void {
    this.talentoApi.getTalentos().subscribe({
      next: (data) => this.talentos.set(data),
      error: () => this.error.set('No se pudieron cargar los talentos disponibles.'),
    });
    this.cargarTalentosOcupados();
  }

  estaOcupado(idTalento: number): boolean {
    return this.talentosOcupados().has(idTalento);
  }

  private cargarTalentosOcupados(): void {
    this.api.getAll().subscribe({
      next: (estrategas) => {
        const idActual = this.data.estratega?.id;
        const ocupados = estrategas
          .filter((estratega) => estratega.id_celula === this.data.idCelula)
          .filter((estratega) => estratega.id !== idActual)
          .map((estratega) => estratega.id_estratega);
        this.talentosOcupados.set(new Set(ocupados));
      },
      error: () => this.talentosOcupados.set(new Set()),
    });
  }

  save(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const payload: CelulaEstrategaPayload = {
      id_celula: this.data.idCelula,
      id_estratega: this.form.controls.id_estratega.value,
    };

    this.saving.set(true);
    this.error.set(null);

    const request = this.data.estratega
      ? this.api.update(this.data.estratega.id, payload)
      : this.api.create(payload);

    request.subscribe({
      next: () => {
        this.saving.set(false);
        this.ref.close(true);
      },
      error: (err: HttpErrorResponse) => {
        this.saving.set(false);
        this.error.set(
          err.error?.message ?? 'No se pudo guardar el estratega. Intenta nuevamente.',
        );
      },
    });
  }

  cancel(): void {
    this.ref.close(false);
  }
}
