import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatIconModule } from '@angular/material/icon';
import { IniciativaApi } from '../iniciativa-api';
import { Iniciativa, IniciativaPayload } from '../iniciativa.model';
import { CelulaApi } from '../../celulas/celula-api';
import { Celula } from '../../celulas/celula.model';
import { TalentoApi } from '../../talentos/talentos-api';
import { Talento } from '../../talentos/talento.model';
import { CatalogoApi } from '../../configuracion/catalogo-api';
import { CatalogoOpcion } from '../../configuracion/catalogo.model';

export interface IniciativaFormData {
  iniciativa: Iniciativa | null;
}

@Component({
  selector: 'app-iniciativa-form-dialog',
  imports: [
    ReactiveFormsModule,
    MatDialogModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatDatepickerModule,
    MatIconModule,
  ],
  templateUrl: './iniciativa-form-dialog.html',
})
export class IniciativaFormDialog implements OnInit {
  private readonly api = inject(IniciativaApi);
  private readonly celulaApi = inject(CelulaApi);
  private readonly talentoApi = inject(TalentoApi);
  private readonly catalogoApi = inject(CatalogoApi);
  private readonly fb = inject(FormBuilder);
  private readonly ref = inject(MatDialogRef<IniciativaFormDialog, boolean>);

  readonly data = inject<IniciativaFormData>(MAT_DIALOG_DATA);
  readonly isEdit = this.data.iniciativa !== null;
  readonly celulas = signal<Celula[]>([]);
  readonly talentos = signal<Talento[]>([]);
  readonly saving = signal(false);
  readonly error = signal<string | null>(null);
  readonly estados = signal<CatalogoOpcion[]>([]);
  readonly hoy = new Date(new Date().setHours(0, 0, 0, 0));

  readonly form = this.fb.group({
    id_planview: this.fb.nonNullable.control(0, [Validators.required, Validators.min(1)]),
    nombre: this.fb.nonNullable.control('', [Validators.required, Validators.maxLength(120)]),
    estado: this.fb.nonNullable.control('seleccione', [Validators.required]),
    id_celula: this.fb.nonNullable.control(0, [Validators.required, Validators.min(1)]),
    id_talento: this.fb.nonNullable.control(0, [Validators.required, Validators.min(1)]),
    personas: this.fb.nonNullable.control(0, [Validators.min(1), Validators.required]),
    capacidad: this.fb.nonNullable.control(0, [Validators.min(1), Validators.required]),
    fecha_inicio: this.fb.control<Date | null>(null, [Validators.required]),
    fecha_fin: this.fb.control<Date | null>(null, [Validators.required]),
    descripcion: this.fb.nonNullable.control('', [Validators.maxLength(500), Validators.required]),
    seguimiento: this.fb.nonNullable.control('', [Validators.maxLength(500), Validators.required]),
  });

  constructor() {
    const iniciativa = this.data.iniciativa;
    if (iniciativa) {
      this.form.reset({
        id_planview: iniciativa.id_planview,
        nombre: iniciativa.nombre,
        estado: iniciativa.estado,
        id_celula: iniciativa.id_celula,
        id_talento: iniciativa.id_talento,
        personas: iniciativa.personas,
        capacidad: iniciativa.capacidad,
        fecha_inicio: this.parseDate(iniciativa.fecha_inicio),
        fecha_fin: this.parseDate(iniciativa.fecha_fin),
        descripcion: iniciativa.descripcion ?? '',
        seguimiento: iniciativa.seguimiento ?? '',
      });
      this.form.controls.id_planview.disable();
    }
  }

  ngOnInit(): void {
    this.celulaApi.getCelulas().subscribe({
      next: (data) => this.celulas.set(data),
      error: () => this.error.set('No se pudieron cargar las células disponibles.'),
    });
    this.talentoApi.getTalentos().subscribe({
      next: (data) => this.talentos.set(data),
      error: () => this.error.set('No se pudieron cargar los talentos disponibles.'),
    });
    this.catalogoApi.listar('ESTADO_INICIATIVA').subscribe({
      next: (data) => this.estados.set(data),
      error: () => this.error.set('No se pudieron cargar los estados de iniciativa.'),
    });
  }

  save(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const value = this.form.getRawValue();
    const payload: IniciativaPayload = {
      ...value,
      fecha_inicio: this.formatDate(value.fecha_inicio),
      fecha_fin: this.formatDate(value.fecha_fin),
    };
    const iniciativa = this.data.iniciativa;
    this.saving.set(true);
    this.error.set(null);

    const request = iniciativa
      ? this.api.update(iniciativa.id_planview, payload)
      : this.api.create(payload);
    request.subscribe({
      next: () => {
        this.saving.set(false);
        this.ref.close(true);
      },
      error: () => {
        this.saving.set(false);
        this.error.set('No se pudo guardar la iniciativa. Intenta nuevamente.');
      },
    });
  }

  cancel(): void {
    this.ref.close(false);
  }

  private parseDate(value?: string | null): Date | null {
    if (!value) {
      return null;
    }
    const [year, month, day] = value.slice(0, 10).split('-').map(Number);
    return new Date(year, month - 1, day);
  }

  /** Convierte el Date del datepicker a `YYYY-MM-DD` para el backend. */
  private formatDate(value: Date | null): string | null {
    if (!value) {
      return null;
    }
    const month = String(value.getMonth() + 1).padStart(2, '0');
    const day = String(value.getDate()).padStart(2, '0');
    return `${value.getFullYear()}-${month}-${day}`;
  }
}
