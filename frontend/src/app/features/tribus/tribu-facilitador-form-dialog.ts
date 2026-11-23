import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatIconModule } from '@angular/material/icon';
import { TribuFacilitadorApi } from './tribu-facilitador-api';
import { TribuFacilitador, TribuFacilitadorPayload } from './tribu-facilitador.model';
import { TribuApi } from './tribu-api';
import { Tribu } from './tribu.model';
import { TalentoApi } from '../talentos/talentos-api';
import { Talento } from '../talentos/talento.model';

export interface TribuFacilitadorFormData {
  facilitador: TribuFacilitador | null;
}

@Component({
  selector: 'app-tribu-facilitador-form-dialog',
  imports: [
    ReactiveFormsModule,
    MatDialogModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatIconModule,
  ],
  templateUrl: './tribu-facilitador-form-dialog.html',
})
export class TribuFacilitadorFormDialog implements OnInit {
  private readonly api = inject(TribuFacilitadorApi);
  private readonly tribuApi = inject(TribuApi);
  private readonly talentoApi = inject(TalentoApi);
  private readonly fb = inject(FormBuilder);
  private readonly ref = inject(MatDialogRef<TribuFacilitadorFormDialog, boolean>);

  readonly data = inject<TribuFacilitadorFormData>(MAT_DIALOG_DATA);

  readonly isEdit = this.data.facilitador !== null;
  readonly tribus = signal<Tribu[]>([]);
  readonly talentos = signal<Talento[]>([]);
  readonly talentosOcupados = signal<Set<number>>(new Set());
  private readonly facilitadores = signal<TribuFacilitador[]>([]);
  readonly saving = signal(false);
  readonly error = signal<string | null>(null);

  readonly form = this.fb.group({
    id_tribu: this.fb.nonNullable.control(0, [Validators.required, Validators.min(1)]),
    id_estratega: this.fb.nonNullable.control(0, [Validators.required, Validators.min(1)]),
  });

  constructor() {
    const facilitador = this.data.facilitador;
    if (facilitador) {
      this.form.reset({
        id_tribu: facilitador.id_tribu,
        id_estratega: facilitador.id_estratega,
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
    this.form.controls.id_tribu.valueChanges.subscribe(() => this.actualizarOcupados());
    this.cargarFacilitadores();
  }

  estaOcupado(idTalento: number): boolean {
    return this.talentosOcupados().has(idTalento);
  }

  private cargarFacilitadores(): void {
    this.api.getAll().subscribe({
      next: (data) => {
        this.facilitadores.set(data);
        this.actualizarOcupados();
      },
      error: () => {
        this.facilitadores.set([]);
        this.actualizarOcupados();
      },
    });
  }

  private actualizarOcupados(): void {
    const idTribu = this.form.controls.id_tribu.value;
    const idActual = this.data.facilitador?.id;
    const ocupados = this.facilitadores()
      .filter((facilitador) => facilitador.id_tribu === idTribu)
      .filter((facilitador) => facilitador.id !== idActual)
      .map((facilitador) => facilitador.id_estratega);
    this.talentosOcupados.set(new Set(ocupados));
  }

  save(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const value = this.form.getRawValue();
    const payload: TribuFacilitadorPayload = {
      id_tribu: value.id_tribu,
      id_estratega: value.id_estratega,
    };

    this.saving.set(true);
    this.error.set(null);

    const request = this.data.facilitador
      ? this.api.update(this.data.facilitador.id, payload)
      : this.api.create(payload);

    request.subscribe({
      next: () => {
        this.saving.set(false);
        this.ref.close(true);
      },
      error: (err: HttpErrorResponse) => {
        this.saving.set(false);
        this.error.set(
          err.error?.message ?? 'No se pudo guardar el facilitador. Intenta nuevamente.',
        );
      },
    });
  }

  cancel(): void {
    this.ref.close(false);
  }
}
