import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatIconModule } from '@angular/material/icon';
import { TalentoCelulaApi } from '../talento-celula-api';
import { TalentoCelula, TalentoCelulaPayload } from '../talento-celula.model';
import { TalentoApi } from '../../../talentos/talentos-api';
import { Talento } from '../../../talentos/talento.model';
import { RolApi } from '../rol_api';
export interface TalentoCelulaFormData {
  talentoCelula: TalentoCelula | null;
  idCelula: number;
}

@Component({
  selector: 'app-talento-celula-form-dialog',
  imports: [
    ReactiveFormsModule,
    MatDialogModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatIconModule,
  ],
  templateUrl: './talento-celula-form-dialog.html',
})
export class TalentoCelulaFormDialog implements OnInit {
  private readonly api = inject(TalentoCelulaApi);
  private readonly talentoApi = inject(TalentoApi);
  private readonly rolApi = inject(RolApi);
  private readonly fb = inject(FormBuilder);
  private readonly ref = inject(MatDialogRef<TalentoCelulaFormDialog, boolean>);

  readonly data = inject<TalentoCelulaFormData>(MAT_DIALOG_DATA);

  readonly roles = signal<string[]>([]);

  readonly isEdit = this.data.talentoCelula !== null;
  readonly talentos = signal<Talento[]>([]);
  readonly talentosOcupados = signal<Set<number>>(new Set());
  readonly saving = signal(false);
  readonly error = signal<string | null>(null);

  readonly form = this.fb.group({
    id_talento: this.fb.nonNullable.control(0, [Validators.required, Validators.min(1)]),
    rol_celula: this.fb.nonNullable.control('', [Validators.required]),
  });

  constructor() {
    const talentoCelula = this.data.talentoCelula;
    if (talentoCelula) {
      this.form.reset({
        id_talento: talentoCelula.id_talento,
        rol_celula: talentoCelula.rol_celula ?? '',
      });
    }
  }

  ngOnInit(): void {
    this.talentoApi.getTalentos().subscribe({
      next: (data) => this.talentos.set(data),
      error: () => this.error.set('No se pudieron cargar los talentos disponibles.'),
    });
    this.rolApi.getRoles().subscribe({
      next: (da) => this.roles.set(da),
      error: () => this.error.set('No se pudieron cargar los roles disponibles.'),
    });
    this.cargarTalentosOcupados();
  }

  estaOcupado(idTalento: number): boolean {
    return this.talentosOcupados().has(idTalento);
  }

  private cargarTalentosOcupados(): void {
    this.api.getTalentosByCelula(this.data.idCelula).subscribe({
      next: (integrantes) => {
        const idActual = this.data.talentoCelula?.id_talento;
        const ocupados = integrantes
          .map((integrante) => integrante.id_talento)
          .filter((idTalento) => idTalento !== idActual);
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

    const value = this.form.getRawValue();
    const payload: TalentoCelulaPayload = {
      id_celula: this.data.idCelula,
      id_talento: value.id_talento,
      rol_celula: value.rol_celula || null,
    };

    this.saving.set(true);
    this.error.set(null);

    const request = this.data.talentoCelula
      ? this.api.update(this.data.talentoCelula.id, payload)
      : this.api.create(payload);

    request.subscribe({
      next: () => {
        this.saving.set(false);
        this.ref.close(true);
      },
      error: (err: HttpErrorResponse) => {
        this.saving.set(false);
        this.error.set(
          err.error?.message ?? 'No se pudo guardar la asignación. Intenta nuevamente.',
        );
      },
    });
  }

  cancel(): void {
    this.ref.close(false);
  }
}
